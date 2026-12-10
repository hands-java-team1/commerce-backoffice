package com.team1.commercebackoffice.product.controller;

import com.team1.commercebackoffice.product.ProductService;
import com.team1.commercebackoffice.product.dto.*;
import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.product.enums.ProductStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping("/products")
    public ResponseEntity<ProductCreateResponse> createProduct(
            @Valid @RequestBody ProductCreateRequest request){
        // TODO: 로그인 세션을 통한 관리자 인증 연동
        // TODO: 등록 관리자 정보 전달
        // TODO: Service 상품 등록 메서드 구현 및 연동
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));

    }

    // 상품 단건 조회
    @GetMapping("/proudcts/{prdouctId}")
    public ResponseEntity<ProductResponse> getProduct(
            @PathVariable Long prdouctId
    ){
        // TODO: 로그인 세션을 통한 관리자 인증 연동
        // TODO: Service 상품 단건 조회 메서드 구현 및 연동
        ProductResponse response = productService.getProduct(prdouctId);
        return ResponseEntity.ok(response);
    }

    // 상품 목록 조회
    @GetMapping("/products")
    public ResponseEntity<List<ProductResponse>> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) ProductStatus status
    ){
        // TODO: 로그인 세션을 통한 관리자 인증 연동
        // TODO: Service 상품 목록 조회 메서드 구현 및 연동
        // TODO: 페이징 정보 반환을 위한 응답 타입 변경
        List<ProductResponse> result = productService.getProducts(
                name,
                page,
                size,
                sortBy,
                direction,
                category,
                status
        );
        return ResponseEntity.ok(result);
    }

    @PutMapping("/proudcts/{proudctId}")
    public ResponseEntity<ProductUpdateResponse> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductUpdateRequest request, @PathVariable String proudctId){

        // TODO: 로그인 세션을 통한 관리자 인증 연동
        // TODO: Service 상품 정보 수정 메서드 구현 및 연동
        // ProductUpdateResponse result = productService.updateProduct(productId, request);

        // TODO: updateProduct 미구현으로 임시 주석처리합니다. 추후 구현완료되면 merge하고 지우세요.
        //return ResponseEntity.ok(result);
        return null;
    }


    @PutMapping("/proudcts/{proudctId}/stock")
    public ResponseEntity<ProductStockUpdateResponse>updateProductStock(){
        return null;
    }

    @PutMapping("/proudcts/{proudctId}/status")
    public ResponseEntity<ProductStatusUpdateResponse> updateProductStatus(){
        return null;
    }

    @DeleteMapping("products/{productId}")
    public ResponseEntity<Void> deleteProduct(){
        return null;
    }





}
