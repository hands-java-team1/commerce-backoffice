package com.team1.commercebackoffice.customer.dto;

import lombok.Getter;

@Getter
public class CustomerUpdateRequest {
    private String customerName;
    private String email;
    private String phoneNumber;
}
