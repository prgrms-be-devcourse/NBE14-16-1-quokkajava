package com.cafeproject.domain.product.service;

import com.cafeproject.domain.product.dto.AdminProductResponse;
import com.cafeproject.domain.product.dto.CustomerProductDTO;
import com.cafeproject.domain.product.dto.ProductModifyRequestDTO;
import com.cafeproject.domain.product.dto.ProductRequestDTO;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.repository.ProductRepository;
import com.cafeproject.global.globalExceptionHandler.BusinessException;
import com.cafeproject.global.rsData.PageDto;
import com.cafeproject.domain.product.exception.ProductError;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Objects;

// 기본은 읽기 전용 트랜잭션, 데이터를 바꾸는 메서드에만 @Transactional을 따로 건다
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
    // 목록은 최신 등록순으로 고정한다 (#199, 정렬 파라미터는 받지 않음)
    private static final Sort LATEST_FIRST = Sort.by(Sort.Direction.DESC, "id");
    // 목록 한 번에 요청할 수 있는 최대 개수
    private static final int MAX_PAGE_SIZE = 100;

    // 요청 값 보정: page는 0 이상, size는 1~MAX_PAGE_SIZE (범위를 벗어나면 에러 대신 가까운 값으로 맞춘다)
    private static PageRequest pageRequest(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE), LATEST_FIRST);
    }

    private final ProductRepository productRepository;
    private final ProductImageStorage productImageStorage;

    // ===== 관리자 API용: 엔티티 대신 AdminProductResponse 반환 =====

    // 관리자 상품 목록 (페이지 단위, #199). onSale이 null이면 전체, 아니면 판매중/판매중지만
    public PageDto<AdminProductResponse> getAdminProducts(Boolean onSale, int page, int size) {
        PageRequest pageRequest = pageRequest(page, size);
        Page<Product> products = onSale == null
                ? productRepository.findAll(pageRequest)
                : productRepository.findByOnSale(onSale, pageRequest);
        return PageDto.from(products, AdminProductResponse::from);
    }

    public AdminProductResponse getAdminProduct(Long id) {
        return AdminProductResponse.from(findById(id));
    }

    // ===== 고객 API용 =====

    // 판매 중인 상품 목록 (페이지 단위, #199)
    public PageDto<CustomerProductDTO> getOnSaleProducts(int page, int size) {
        return PageDto.from(
                productRepository.findByOnSaleTrue(pageRequest(page, size)),
                CustomerProductDTO::new
        );
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public long count() {
        return productRepository.count();
    }

    // 엔티티 반환 유지: 주문 테스트(AdminOrderControllerTest)가 생성한 Product를 주문에 담아 사용함
    @Transactional
    public Product create(ProductRequestDTO dto) {
        Product product = Product.create(
                dto.name(),
                dto.origin(),
                dto.description(),
                dto.imageUrl(),
                dto.price(),
                dto.onSaleOrDefault()
        );
        return productRepository.save(product);
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProductError.NOT_FOUND));
    }

    public List<Product> findByName(String name) {
        return productRepository.findByName(name);
    }

    /**
     * 서비스에서 삭제하는 삭제는 비공개 처리로 이걸 사용해서는 안되고 이건 명세서 범위 밖
     * @param post
     */
    @Transactional
    public void delete(Product post) {
        productRepository.delete(post);
    }

    /**
     * 서비스에서 삭제하는 삭제는 비공개 처리로 이걸 사용해서는 안되고 이건 명세서 범위 밖
     * @param id
     */
    @Transactional
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    @Transactional
    public void flush() {
        productRepository.flush();
    }

    public List<Product> findByOnSale(boolean onSale) {
        return productRepository.findByOnSale(onSale);
    }

    /**
     * 관리자 상품 수정 (PUT). 수정 규칙은 Product.update() 참고.
     * 조회와 수정을 한 트랜잭션에서 처리 → dirty checking으로 반영되므로 save를 명시적으로 호출하지 않음.
     */
    @Transactional
    public AdminProductResponse modify(Long id, ProductModifyRequestDTO reqBody) {
        Product product = findById(id);
        String oldImageUrl = product.getImageUrl();
        product.update(
                reqBody.name(),
                reqBody.origin(),
                reqBody.description(),
                reqBody.imageUrl(),
                reqBody.price(),
                reqBody.onSale()
        );

        // 이미지가 바뀌었으면 이전 업로드 파일을 정리한다 (#188)
        // 저장이 확정(커밋)된 뒤에만 지운다: 수정이 실패해서 되돌려지면 이전 이미지를 계속 써야 하므로
        if (!Objects.equals(oldImageUrl, product.getImageUrl())) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    productImageStorage.deleteIfUnused(oldImageUrl);
                }
            });
        }
        return AdminProductResponse.from(product);
    }

    // 관리자 판매 상태 변경 (PATCH)
    @Transactional
    public void changeOnSale(Long id, boolean onSale) {
        Product product = findById(id);
        product.changeOnSale(onSale);
    }

    public Product findLatest() {
        return productRepository.findFirstByOrderByIdDesc()
                .orElseThrow(() -> new BusinessException(ProductError.NOT_FOUND));
    }

    public CustomerProductDTO findOnSaleById(long id) {
        return productRepository.findByIdAndOnSaleTrue(id)
                .map(CustomerProductDTO::new)
                .orElseThrow(() -> new BusinessException(ProductError.NOT_FOUND));
    }

    @Transactional
    public void deleteAllInBatch() {
        productRepository.deleteAllInBatch();
    }
}
