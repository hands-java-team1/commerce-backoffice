package com.team1.commercebackoffice.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class OrderCreateRequest {
    @NotNull(message = "고객 ID는 필수 입력값 입니다.")
    private Long customerId;
    @NotNull(message = "상품 ID는 필수 입력값 입니다.")
    private Long productId;
    @NotNull(message = "주문 수량을 입력해 주세요.")
    @Min(message = "주문 수량은 1개 이상 입니다.", value = 1)
    private Long orderQuantity;
}
