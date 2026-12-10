package com.team1.commercebackoffice.admin.dto;

import com.team1.commercebackoffice.admin.enums.AdminStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AdminStatusUpdateRequest {

    @NotNull(message = "상태는 필수입니다.")
    private AdminStatus status;
}
