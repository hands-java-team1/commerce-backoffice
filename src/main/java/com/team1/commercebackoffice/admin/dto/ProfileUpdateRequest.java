package com.team1.commercebackoffice.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class ProfileUpdateRequest {
    @NotBlank(message = "이름 은 필수 입력 입니다.")
    private String name;
    @NotBlank(message = "이메일 은 필수 입력 입니다.")
    @Email(message = "이메일 형식만 입력해주세요.")
    private String email;
    @NotBlank(message = "휴대폰번호는 필수입력입니다.")
    @Pattern(regexp = "^010-\\d{4}-\\d{4}$", message = "올바른 휴대폰 번호 형식이 아닙니다.")
    private String phoneNumber;
}
