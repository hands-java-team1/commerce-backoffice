package com.team1.commercebackoffice.product.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ProductStockUpdateRequest {
    @NotNull(message = "재고를 입력해주세요.")
    private Integer stock;

    // TODO: Entity 또는 Service에서 재고에 따른 상품 상태 자동 변경
    // 재고가 0 이하인 경우 품절 상태로 변경
    // 재고가 1 이상인 경우 판매중 상태로 변경
    // 단종 상품은 재고 변경과 관계없이 단종 상태 유지
}
