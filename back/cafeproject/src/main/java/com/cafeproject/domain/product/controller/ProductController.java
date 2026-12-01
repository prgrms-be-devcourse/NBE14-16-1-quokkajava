package com.cafeproject.domain.product.controller;

import com.cafeproject.domain.product.dto.CustomerProductDTO;
import com.cafeproject.domain.product.service.ProductService;
import com.cafeproject.global.page.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/products")
@RestController
@RequiredArgsConstructor
@Tag(name = "ProductController", description = "customer - Products")
public class ProductController {
    private final ProductService productService;


    // GET /api/products?page=0&size=12 (page는 0부터, 최신 등록순)
    @GetMapping
    @Operation(summary = "다건 조회 (페이징)")
    public PageResponse<CustomerProductDTO> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return productService.getOnSaleProducts(page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "단건 조회")
    public CustomerProductDTO getItem(
            @PathVariable long id
    ) {
        return productService.findOnSaleById(id);
    }
}
