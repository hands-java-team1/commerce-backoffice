package com.team1.commercebackoffice.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CustomerUpdateRequest {
    @NotBlank
    private String customerName;
    @Email(message = "이메일 형식을 준수하여 입력해 주십시오.")
    @NotBlank
    private String email;
    @NotBlank
    private String phoneNumber;
}
