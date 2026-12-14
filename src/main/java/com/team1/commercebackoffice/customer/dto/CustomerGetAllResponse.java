package com.team1.commercebackoffice.customer.dto;

import com.team1.commercebackoffice.customer.entity.Customer;
import com.team1.commercebackoffice.customer.enums.CustomerStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CustomerGetAllResponse {
    private final Long id;
    private final String customerName;
    private final String email;
    private final String phoneNumber;
    private final CustomerStatus status;
    private final LocalDateTime createdAt;

    // 도전과제: 고객 조회 데이터 확장(주문 기반 집계 정보)
    private final Long totalOrders;
    private final Long totalPrice;

    public static CustomerGetAllResponse from(Customer customer, Long totalOrders, Long totalPrice) {
        return new CustomerGetAllResponse(
                customer.getId(), customer.getCustomerName(), customer.getEmail(),
                customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt(), totalOrders, totalPrice
        );
    }
}