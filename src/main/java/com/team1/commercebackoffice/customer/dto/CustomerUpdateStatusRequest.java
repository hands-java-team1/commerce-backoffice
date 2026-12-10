package com.team1.commercebackoffice.customer.dto;

import com.team1.commercebackoffice.customer.enums.CustomerStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CustomerUpdateStatusRequest {
    @NotBlank
    private CustomerStatus status;
}
