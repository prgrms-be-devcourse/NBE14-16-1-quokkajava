package com.cafeproject.domain.product.service;

import com.cafeproject.domain.product.controller.AdminProductController;
import com.cafeproject.domain.product.controller.ProductController;
import com.cafeproject.domain.product.dto.CustomerProductDTO;
import com.cafeproject.domain.product.dto.ProductRequestDTO;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.repository.ProductRepository;
import com.cafeproject.global.globalExceptionHandler.BusinessException;
import com.cafeproject.global.globalExceptionHandler.ProductError;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public long count() {
        return productRepository.count();
    }

    public Product create(ProductRequestDTO dto) {
        Product post = new Product(dto);
        return productRepository.save(post);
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
    public void delete(Product post) {
        productRepository.delete(post);
    }

    /**
     * 서비스에서 삭제하는 삭제는 비공개 처리로 이걸 사용해서는 안되고 이건 명세서 범위 밖
     * @param id
     */
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    public void flush() {
        productRepository.flush();
    }

    public List<Product> findByOnSale(boolean onSale) {
        return productRepository.findByOnSale(onSale);
    }

    /**
     * admin product 수정 (#157)
     * 규칙: null(안 보낸 필드)이면 기존 값 유지, 보낸 값은 그대로 반영
     * - 가격 0원도 반영 (음수는 @PositiveOrZero에서 차단)
     * - 선택 필드(origin, description, imageUrl)에 빈 문자열을 보내면 값을 비움(null)
     * - name은 컨트롤러 검증에서 공백을 막으므로 여기선 null 여부만 확인
     * 트랜잭션 안에서 dirty checking으로 반영되므로 save를 명시적으로 호출하지 않음.
     */
    public void modify(Product product, AdminProductController.PostModifyReqBody reqBody) {
        if (reqBody.name() != null) {
            product.setName(reqBody.name());
        }
        if (reqBody.origin() != null) {
            product.setOrigin(emptyToNull(reqBody.origin()));
        }
        if (reqBody.description() != null) {
            product.setDescription(emptyToNull(reqBody.description()));
        }
        if (reqBody.imageUrl() != null) {
            product.setImageUrl(emptyToNull(reqBody.imageUrl()));
        }
        if (reqBody.price() != null) {
            product.setPrice(reqBody.price());
        }
        if (reqBody.onSale() != null) {
            product.setOnSale(reqBody.onSale());
        }
    }

    // 생성 시 안 보낸 선택 필드가 null로 저장되는 것과 맞추기 위해 빈 문자열은 null로 저장
    private String emptyToNull(String value) {
        return value.isBlank() ? null : value;
    }
    public void modify(Product product, boolean onSale) {
        product.setOnSale(onSale);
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

    public void deleteAllInBatch() {
        productRepository.deleteAllInBatch();
    }
}
