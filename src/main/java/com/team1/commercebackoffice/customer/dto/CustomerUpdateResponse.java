package com.team1.commercebackoffice.customer.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CustomerUpdateResponse {
    private final String  customerName;
    private final String  email;
    private final String  phoneNumber;
    private final LocalDateTime updatedAt;
}
