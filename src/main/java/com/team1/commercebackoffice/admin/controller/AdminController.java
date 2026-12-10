package com.team1.commercebackoffice.admin.controller;

import com.team1.commercebackoffice.admin.dto.*;
import com.team1.commercebackoffice.admin.enums.AdminRole;
import com.team1.commercebackoffice.admin.enums.AdminStatus;
import com.team1.commercebackoffice.admin.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// TODO: 도전 기능 RBAC 적용 시 SUPER 권한 검증
@RestController
@RequestMapping("/admins")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping
    public ResponseEntity<AdminListResponse> getAdmins(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) AdminRole role,
            @RequestParam(required = false) AdminStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(adminService.getAdmins(keyword, role, status, page, size, sortBy, direction));
    }

    @GetMapping("/{adminId}")
    public ResponseEntity<AdminResponse> getAdmin(@PathVariable Long adminId) {
        return ResponseEntity.ok(adminService.getAdmin(adminId));
    }

    @PutMapping("/{adminId}")
    public ResponseEntity<AdminResponse> updateAdmin(@PathVariable Long adminId,
                                                     @Valid @RequestBody AdminUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateAdmin(adminId, request));
    }

    @PutMapping("/{adminId}/role")
    public ResponseEntity<AdminResponse> updateAdminRole(@PathVariable Long adminId,
                                                         @Valid @RequestBody AdminRoleUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateAdminRole(adminId, request));
    }

    @PutMapping("/{adminId}/status")
    public ResponseEntity<AdminResponse> updateAdminStatus(@PathVariable Long adminId,
                                                           @Valid @RequestBody AdminStatusUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateAdminStatus(adminId, request));
    }

    @DeleteMapping("/{adminId}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable Long adminId) {
        adminService.deleteAdmin(adminId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/{adminId}/approve")
    public ResponseEntity<AdminResponse> updateAdminApprove(@PathVariable Long adminId) {
        return ResponseEntity.ok(adminService.updateAdminApprove(adminId));
    }

    @PutMapping("/{adminId}/reject")
    public ResponseEntity<AdminResponse> updateAdminReject(@PathVariable Long adminId,
                                                           @Valid @RequestBody AdminRejectRequest request) {
        return ResponseEntity.ok(adminService.updateAdminReject(adminId, request));
    }
}
