package com.team1.commercebackoffice.product.dto;

import com.team1.commercebackoffice.product.enums.ProductStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ProductUpdateStatusRequest {

    @NotNull(message = "상품 상태를 선택해주세요.")
    private ProductStatus status;
}
