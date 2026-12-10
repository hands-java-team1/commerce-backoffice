package com.team1.commercebackoffice.customer.dto;

import com.team1.commercebackoffice.customer.enums.CustomerStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CustomerUpdateStatusResponse {
    private final String customerName;
    private final CustomerStatus status;
}
