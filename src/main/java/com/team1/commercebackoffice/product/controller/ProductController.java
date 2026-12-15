package com.team1.commercebackoffice.product.controller;

import com.team1.commercebackoffice.auth.constant.SessionConst;
import com.team1.commercebackoffice.common.response.ApiResponse;
import com.team1.commercebackoffice.product.ProductService;
import com.team1.commercebackoffice.product.dto.*;
import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.product.enums.ProductStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping("/products")
    public ResponseEntity<ApiResponse<ProductCreateResponse>> createProduct(
            @Valid @RequestBody ProductCreateRequest request,
            @SessionAttribute(name = SessionConst.ADMIN_ID) Long adminId){
        
        // TODO: 등록 관리자 정보 전달
        // TODO: Service 상품 등록 메서드 구현 및 연동
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED, productService.create(request, adminId)));

    }
    // 상품 단건 조회
    @GetMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProduct(
            @PathVariable Long productId
    ){

        ProductResponse response = productService.getProduct(productId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // 상품 목록 조회
    @GetMapping("/products")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) ProductStatus status
    ){


        Page<ProductResponse> result = productService.getProducts(
                name,
                page,
                size,
                sortBy,
                direction,
                category,
                status
        );
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PutMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<ProductUpdateResponse>> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductUpdateRequest request){

        ProductUpdateResponse result = productService.updateProduct(productId, request);
        return ResponseEntity.ok(ApiResponse.success(result));
    }


    @PutMapping("/products/{productId}/stock")
    public ResponseEntity<ApiResponse<ProductStockUpdateResponse>> updateProductStock(
            @PathVariable Long productId,
            @Valid @RequestBody ProductStockUpdateRequest request
    ){
        ProductStockUpdateResponse response = productService.updateStock(productId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/products/{productId}/status")
    public ResponseEntity<ApiResponse<ProductStatusUpdateResponse>> updateProductStatus(
            @PathVariable Long productId,
            @Valid @RequestBody ProductStatusUpdateRequest request
    ){
        ProductStatusUpdateResponse result = productService.updateStatus(productId, request);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductDeleteRequest request
    ) {
        productService.deleteProduct(productId, request);

        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "상품이 삭제되었습니다."));
    }





}
