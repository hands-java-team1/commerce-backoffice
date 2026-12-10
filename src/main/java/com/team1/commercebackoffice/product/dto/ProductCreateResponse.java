package com.team1.commercebackoffice.product.dto;

import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.product.enums.ProductStatus;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ProductCreateResponse {
    private final Long id;
    private final String name;
    private final Category category;
    private final Integer price;
    private final Integer stock;
    private final ProductStatus status;
    private final LocalDateTime createdAt;

    public ProductCreateResponse(Long id, String name, Category category, Integer price, Integer stock, ProductStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.status = status;
        this.createdAt = createdAt;
    }
}
