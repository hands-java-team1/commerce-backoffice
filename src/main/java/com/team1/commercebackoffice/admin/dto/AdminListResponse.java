package com.team1.commercebackoffice.admin.dto;

import com.team1.commercebackoffice.admin.entity.Admin;
import org.springframework.data.domain.Page;

import java.util.List;

public record AdminListResponse(
        List<AdminResponse> admins,
        int currentPage,
        int pageSize,
        long totalElements,
        int totalPages
) {

    public static AdminListResponse from(Page<Admin> page) {
        return new AdminListResponse(
                page.getContent().stream().map(AdminResponse::from).toList(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
