package com.team1.commercebackoffice.admin.controller;

import com.team1.commercebackoffice.admin.dto.PasswordUpdateRequest;
import com.team1.commercebackoffice.admin.dto.ProfileResponse;
import com.team1.commercebackoffice.admin.dto.ProfileUpdateRequest;
import com.team1.commercebackoffice.admin.service.AdminService;
import com.team1.commercebackoffice.auth.constant.SessionConst;
import com.team1.commercebackoffice.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
@RequestMapping("/admins/me")
@RequiredArgsConstructor
public class ProfileController {

    private final AdminService adminService;

    @GetMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfile(@SessionAttribute(SessionConst.ADMIN_ID) Long adminId) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getProfile(adminId)));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(@SessionAttribute(SessionConst.ADMIN_ID) Long adminId,
                                                                      @Valid @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(adminService.updateProfile(adminId, request)));
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponse<Void>> updatePassword(@SessionAttribute(SessionConst.ADMIN_ID) Long adminId,
                                                            @Valid @RequestBody PasswordUpdateRequest request) {
        adminService.updatePassword(adminId, request);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "비밀번호가 변경되었습니다."));
    }
}
