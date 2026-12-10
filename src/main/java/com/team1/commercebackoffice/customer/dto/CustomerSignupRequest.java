package com.team1.commercebackoffice.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CustomerSignupRequest {
    @NotBlank
    private String customerName;
    @Email
    @NotBlank
    private String email;
    @NotBlank
    private String phoneNumber;
}
