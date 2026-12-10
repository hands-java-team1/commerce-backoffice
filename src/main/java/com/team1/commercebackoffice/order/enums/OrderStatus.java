package com.team1.commercebackoffice.order.enums;

import lombok.Getter;

@Getter
public enum OrderStatus {
    PREPARING("준비중"),
    SHIPPING("배송중"),
    DELIVERED("배송완료"),
    CANCELLED("취소됨");

    private final String orderStatus;

    OrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
}
