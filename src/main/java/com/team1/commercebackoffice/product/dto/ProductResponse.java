package com.team1.commercebackoffice.product.dto;

import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.product.enums.ProductStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ProductResponse {
    private final Long id;
    private final String name;
    private final Category category;
    private final Integer price;
    private final Integer stock;
    private final ProductStatus status;
    private final LocalDateTime createdAt;

    // TODO: 다대일 연관관계를 통해 등록 관리자 정보 조회
    private final String adminName;
    private final String adminEmail;

    public ProductResponse(Long id, String name, Category category, Integer price, Integer stock, ProductStatus status, LocalDateTime createdAt, String adminName, String adminEmail) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.status = status;
        this.createdAt = createdAt;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
    }

    // TODO: 목록 조회에서는 관리자 이메일 제외
    // TODO: 목록 조회 시 페이징, 검색, 정렬 및 필터링 적용
}
