package com.team1.commercebackoffice.product.dto;

import com.team1.commercebackoffice.product.enums.Category;
import lombok.Getter;

@Getter
public class ProductUpdateResponse {
    private final Long id;
    private final String name;
    private final Category category;
    private final Integer price;

    public ProductUpdateResponse(Long id, String name, Category category, Integer price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }
}
