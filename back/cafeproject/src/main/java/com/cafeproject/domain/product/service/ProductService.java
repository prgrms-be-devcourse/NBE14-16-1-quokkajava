package com.cafeproject.domain.product.service;

import com.cafeproject.domain.product.dto.AdminProductResponse;
import com.cafeproject.domain.product.dto.CustomerProductDTO;
import com.cafeproject.domain.product.dto.ProductModifyRequestDTO;
import com.cafeproject.domain.product.dto.ProductRequestDTO;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.repository.ProductRepository;
import com.cafeproject.global.globalExceptionHandler.BusinessException;
import com.cafeproject.global.globalExceptionHandler.ProductError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// 기본은 읽기 전용 트랜잭션, 데이터를 바꾸는 메서드에만 @Transactional을 따로 건다
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository productRepository;

    // ===== 관리자 API용: 엔티티 대신 AdminProductResponse 반환 =====

    public List<AdminProductResponse> getAdminProducts() {
        return productRepository.findAll().stream()
                .map(AdminProductResponse::from)
                .toList();
    }

    public List<AdminProductResponse> getAdminProducts(boolean onSale) {
        return productRepository.findByOnSale(onSale).stream()
                .map(AdminProductResponse::from)
                .toList();
    }

    public AdminProductResponse getAdminProduct(Long id) {
        return AdminProductResponse.from(findById(id));
    }

    // ===== 고객 API용 =====

    public List<CustomerProductDTO> getOnSaleProducts() {
        return productRepository.findByOnSale(true).stream()
                .map(CustomerProductDTO::new)
                .toList();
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
        Optional<Product> product = productRepository.findById(id);
        if(product.isEmpty()){
            throw new BusinessException(ProductError.NOT_FOUND);
        }

        return product.get();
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
        product.update(
                reqBody.name(),
                reqBody.origin(),
                reqBody.description(),
                reqBody.imageUrl(),
                reqBody.price(),
                reqBody.onSale()
        );
        return AdminProductResponse.from(product);
    }

    // 관리자 판매 상태 변경 (PATCH)
    @Transactional
    public void changeOnSale(Long id, boolean onSale) {
        Product product = findById(id);
        product.changeOnSale(onSale);
    }

    public Product findLatest() {
        Optional<Product> product = productRepository.findFirstByOrderByIdDesc();
        if(product.isEmpty()){
            throw new BusinessException(ProductError.NOT_FOUND);
        }

        return product.get();
    }

    public CustomerProductDTO findOnSaleById(long id) {
        Optional<Product> product = productRepository.findByIdAndOnSaleTrue(id);
        if (product.isEmpty()){
            throw new BusinessException(ProductError.NOT_FOUND);
        }
        Product _product = product.get();
        return new CustomerProductDTO(_product);
    }

    @Transactional
    public void deleteAllInBatch() {
        productRepository.deleteAllInBatch();
    }
}
