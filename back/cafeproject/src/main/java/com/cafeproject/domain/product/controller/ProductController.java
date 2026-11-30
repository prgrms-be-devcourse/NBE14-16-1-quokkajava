package com.cafeproject.domain.product.controller;

import com.cafeproject.domain.product.dto.CustomerProductDTO;
import com.cafeproject.domain.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/products")
@RestController
@RequiredArgsConstructor
@Tag(name = "ProductController", description = "customer - Products")
public class ProductController {
    private final ProductService productService;


    @GetMapping
    @Operation(summary = "다건 조회")
    public List<CustomerProductDTO> getAllItems() {
        return productService.getOnSaleProducts();
    }

    @GetMapping("/{id}")
    @Operation(summary = "단건 조회")
    public CustomerProductDTO getItem(
            @PathVariable long id
    ) {
        return productService.findOnSaleById(id);
    }
}
