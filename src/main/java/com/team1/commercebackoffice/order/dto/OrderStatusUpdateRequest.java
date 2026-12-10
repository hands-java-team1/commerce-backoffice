package com.team1.commercebackoffice.order.dto;

import com.team1.commercebackoffice.order.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class OrderStatusUpdateRequest {
    @NotNull(message = "주문상태를 입력해주세요.")
    private OrderStatus status;
}
