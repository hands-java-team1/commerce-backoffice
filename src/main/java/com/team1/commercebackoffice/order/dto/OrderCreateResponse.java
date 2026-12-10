package com.team1.commercebackoffice.order.dto;

import com.team1.commercebackoffice.order.enums.OrderStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class OrderCreateResponse {
    private final Long orderId;
    private final String orderNumber;
    private final Long customerId;
    private final String customerName;
    private final Long productId;
    private final String productName;
    private final Long orderQuantity;
    private final Long totalPrice;
    private final LocalDateTime createdAt;
    private final OrderStatus orderStatus;
    private final String adminName;

    public OrderCreateResponse(Long orderId, String orderNumber, Long customerId, String customerName, Long productId, String productName, Long orderQuantity, Long totalPrice, LocalDateTime createdAt, OrderStatus orderStatus, String adminName) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.customerId = customerId;
        this.customerName = customerName;
        this.productId = productId;
        this.productName = productName;
        this.orderQuantity = orderQuantity;
        this.totalPrice = totalPrice;
        this.createdAt = createdAt;
        this.orderStatus = orderStatus;
        this.adminName = adminName;
    }
}
