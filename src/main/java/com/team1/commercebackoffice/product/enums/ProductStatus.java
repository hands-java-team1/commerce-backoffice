package com.team1.commercebackoffice.product.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProductStatus {
    ON_SALE("판매 중"),
    SOLD_OUT("품절"),
    DISCONTINUED("판매 종료");

    private final String description;

}
