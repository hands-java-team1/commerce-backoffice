package com.team1.commercebackoffice.product.dto;

import com.team1.commercebackoffice.product.enums.ProductStatus;
import lombok.Getter;

@Getter
public class ProductStockUpdateResponse {
    private final Long id;
    private final Integer stock;

    // 재고 변경에 따라 자동으로 갱신된 상품 상태 반환
    private final ProductStatus status;

    public ProductStockUpdateResponse(Long id, Integer stock, ProductStatus status) {
        this.id = id;
        this.stock = stock;
        this.status = status;
    }
}
