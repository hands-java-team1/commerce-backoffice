package com.team1.commercebackoffice.customer.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CustomerSignupRequest {
    @NotBlank
    private String customerName;
    private String email;
    private String phoneNumber;
}
