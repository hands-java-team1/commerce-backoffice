package com.team1.commercebackoffice.admin.dto;

import com.team1.commercebackoffice.admin.entity.Admin;
import com.team1.commercebackoffice.admin.enums.AdminRole;
import com.team1.commercebackoffice.admin.enums.AdminStatus;

import java.time.LocalDateTime;

public record AdminResponse(
        Long id,
        String name,
        String email,
        String phone,
        AdminRole role,
        AdminStatus status,
        LocalDateTime createdAt,
        LocalDateTime approvedAt
) {

    public static AdminResponse from(Admin admin) {
        return new AdminResponse(
                admin.getId(),
                admin.getName(),
                admin.getEmail(),
                admin.getPhone(),
                admin.getRole(),
                admin.getStatus(),
                admin.getCreatedAt(),
                admin.getApprovedAt()
        );
    }
}
