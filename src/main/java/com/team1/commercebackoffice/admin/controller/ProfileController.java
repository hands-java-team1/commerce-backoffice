package com.team1.commercebackoffice.admin.controller;

import com.team1.commercebackoffice.admin.dto.PasswordUpdateRequest;
import com.team1.commercebackoffice.admin.dto.ProfileResponse;
import com.team1.commercebackoffice.admin.dto.ProfileUpdateRequest;
import com.team1.commercebackoffice.admin.service.AdminService;
import com.team1.commercebackoffice.auth.constant.SessionConst;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
    public ResponseEntity<ProfileResponse> getProfile(@SessionAttribute(SessionConst.ADMIN_ID) Long adminId) {
        return ResponseEntity.ok(adminService.getProfile(adminId));
    }

    @PutMapping
    public ResponseEntity<ProfileResponse> updateProfile(@SessionAttribute(SessionConst.ADMIN_ID) Long adminId,
                                                         @Valid @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateProfile(adminId, request));
    }

    @PutMapping("/password")
    public ResponseEntity<Void> updatePassword(@SessionAttribute(SessionConst.ADMIN_ID) Long adminId,
                                               @Valid @RequestBody PasswordUpdateRequest request) {
        adminService.updatePassword(adminId, request);
        return ResponseEntity.ok().build();
    }
}
