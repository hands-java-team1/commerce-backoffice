package com.team1.commercebackoffice.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class PasswordUpdateRequest {
    @NotBlank(message = "이전비밀번호를 입력해주세요")
    private String currentPassword;
    @NotBlank(message = "변경할 비밀번호를 입력해주세요")
    @Size(message = "비밀번호는 최소 8자 이상이어야 합니다.", min = 8)
    private String newPassword;
}
