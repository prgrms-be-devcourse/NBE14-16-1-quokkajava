package com.cafeproject.domain.product.repository;

import com.cafeproject.domain.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>  {
    List<Product> findByName(String name);
    List<Product> findByOnSale(boolean onSale);
    List<Product> findByOnSaleTrue();

    Optional<Product> findFirstByOrderByIdDesc();
    Optional<Product> findByIdAndOnSaleTrue(Long id);
}