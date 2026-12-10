package com.team1.commercebackoffice.order.dto;

import com.team1.commercebackoffice.order.enums.OrderStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class OrderDetailResponse {
    private final Long orderId;
    private final String orderNumber;
    private final String customerName;
    private final String customerEmail;
    private final String productName;
    private final Long orderQuantity;
    private final Long totalPrice;
    private final LocalDateTime createdAt;
    private final OrderStatus orderStatus;
    private final String adminName;
    private final String adminEmail;
    // 관리자 역할 Enum 구현 후 자료형 변경
    private final String adminRole;

    public OrderDetailResponse(Long orderId, String orderNumber, String customerName,String customerEmail, String productName, Long orderQuantity,
                               Long totalPrice, LocalDateTime createdAt, OrderStatus orderStatus, String adminName, String adminEmail, String adminRole) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.productName = productName;
        this.orderQuantity = orderQuantity;
        this.totalPrice = totalPrice;
        this.createdAt = createdAt;
        this.orderStatus = orderStatus;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        // 관리자 역할 Enum 구현 후 자료형 변경
        this.adminRole = adminRole;
    }
}
