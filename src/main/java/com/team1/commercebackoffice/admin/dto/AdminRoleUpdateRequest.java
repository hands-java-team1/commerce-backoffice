package com.team1.commercebackoffice.admin.dto;

import com.team1.commercebackoffice.admin.enums.AdminRole;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AdminRoleUpdateRequest {

    @NotNull(message = "역할은 필수입니다.")
    private AdminRole role;
}
