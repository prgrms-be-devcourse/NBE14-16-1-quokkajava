package com.cafeproject.domain.product.controller;

import com.cafeproject.domain.product.dto.AdminProductResponse;
import com.cafeproject.domain.product.dto.ProductImageUploadResponse;
import com.cafeproject.domain.product.dto.ProductModifyRequestDTO;
import com.cafeproject.domain.product.dto.ProductOnSaleRequestDTO;
import com.cafeproject.domain.product.dto.ProductRequestDTO;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.service.ProductImageStorage;
import com.cafeproject.domain.product.service.ProductService;
import com.cafeproject.global.page.PageResponse;
import com.cafeproject.global.rsData.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequestMapping("/api/admin/products")
@RestController
@RequiredArgsConstructor
@Tag(name = "AdminProductController", description = "Admin - Products")
public class AdminProductController {
    private final ProductService productService;
    private final ProductImageStorage productImageStorage;

    // GET /api/admin/products?onSale=true&page=0&size=20 (onSale 생략 = 전체, page는 0부터, 최신 등록순)
    @GetMapping
    @Operation(summary = "다건 조회 (페이징, onSale 필터)")
    public PageResponse<AdminProductResponse> getAllItems(
            @RequestParam(required = false) Boolean onSale,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return productService.getAdminProducts(onSale, page, size);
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


    // 상품 이미지 업로드 (#188): multipart/form-data, 항목 이름 "file"
    // 응답의 url을 상품 등록·수정의 imageUrl로 보낸다 (이미지 서버가 생기기 전까지 백엔드가 직접 저장)
    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "이미지 업로드")
    public RsData<ProductImageUploadResponse> uploadImage(
            @RequestParam("file") MultipartFile file
    ) {
        String url = productImageStorage.store(file);
        return new RsData<>(
                HttpStatus.CREATED,
                "이미지가 업로드되었습니다.",
                new ProductImageUploadResponse(url)
        );
    }

    // 업로드한 이미지 삭제 (#188): 업로드 후 상품 저장이 실패했을 때 정리용. 상품이 쓰는 이미지는 409
    @DeleteMapping("/images/{name}")
    @Operation(summary = "업로드 이미지 삭제")
    public RsData<Void> deleteImage(
            @PathVariable String name
    ) {
        productImageStorage.delete(name);
        return new RsData<>(
                HttpStatus.OK,
                "이미지를 삭제했습니다.",
                null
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
