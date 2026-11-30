package com.cafeproject.domain.product.controller;

import com.cafeproject.domain.product.dto.AdminProductResponse;
import com.cafeproject.domain.product.dto.ProductModifyRequestDTO;
import com.cafeproject.domain.product.dto.ProductOnSaleRequestDTO;
import com.cafeproject.domain.product.dto.ProductRequestDTO;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.service.ProductService;
import com.cafeproject.global.rsData.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RequestMapping("/api/admin/products")
@RestController
@RequiredArgsConstructor
@Tag(name = "AdminProductController", description = "Adㅡin - Products")
public class AdminProductController {
    private final ProductService productService;

    @GetMapping
    @Operation(summary = "다건 조회")
    public List<AdminProductResponse> getAllItems() {
        return productService.getAdminProducts();
    }

    // GET /api/admin/products?onSale=true
    @GetMapping(params = "onSale")
    @Operation(summary = "다건 조회 + 쿼리 온세일")
    public List<AdminProductResponse> getItems(@RequestParam boolean onSale) {
        return productService.getAdminProducts(onSale);
    }

    @GetMapping("/{id}")
    @Operation(summary = "단건 조회")
    public AdminProductResponse getItem(
            @PathVariable long id
    ) {
        return productService.getAdminProduct(id);
    }


    @PostMapping
    @Operation(summary = "생성")
    public RsData<AdminProductResponse> write(
            @RequestBody @Valid ProductRequestDTO reqBody
    ) {
        Product product = productService.create(reqBody);
        return new RsData<>(
                HttpStatus.CREATED,
                "%d번 상품이 생성되었습니다.".formatted(product.getId()),
                AdminProductResponse.from(product)
        );
    }


    @PutMapping("/{id}")
    @Operation(summary = "수정")
    public RsData<AdminProductResponse> modify(
            @PathVariable long id,
            @RequestBody @Valid ProductModifyRequestDTO reqBody
    ) {
        AdminProductResponse product = productService.modify(id, reqBody);

        return new RsData<>(
                HttpStatus.OK,
                "%d번 상품이 수정되었습니다.".formatted(id),
                product
        );
    }


    @PatchMapping("/{id}")
    @Operation(summary = "onSale 수정")
    public RsData<Void> modify(
            @PathVariable long id,
            @RequestBody @Valid ProductOnSaleRequestDTO reqBody
    ) {
        productService.changeOnSale(id, reqBody.onSale());

        return new RsData<>(
                HttpStatus.OK,
                "%d번 상품이 수정되었습니다.".formatted(id),
                null
        );
    }
    /*
    @DeleteMapping("/{id}")
    @Transactional
    @Operation(summary = "삭제")
    public RsData<Void> delete(@PathVariable long id) {
        Product post = productService.findById(id);
        productService.delete(post);

        return new RsData<>(
                HttpStatus.NO_CONTENT,
                "%d번 상품이 영구 삭제되었습니다.".formatted(id)
                ,null
        );
    }
    */

}
