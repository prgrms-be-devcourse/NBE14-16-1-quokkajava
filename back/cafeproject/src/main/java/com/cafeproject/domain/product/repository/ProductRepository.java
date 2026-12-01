package com.cafeproject.domain.product.repository;

import com.cafeproject.domain.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>  {
    List<Product> findByName(String name);
    List<Product> findByOnSale(boolean onSale);
    Page<Product> findByOnSale(boolean onSale, Pageable pageable);
    List<Product> findByOnSaleTrue();
    Page<Product> findByOnSaleTrue(Pageable pageable);

    Optional<Product> findFirstByOrderByIdDesc();
    Optional<Product> findByIdAndOnSaleTrue(Long id);

    // 업로드 이미지를 상품이 쓰고 있는지 (#188 업로드 이미지 삭제 전 확인)
    boolean existsByImageUrl(String imageUrl);
}