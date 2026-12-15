package com.team1.commercebackoffice.auth.controller;

import com.team1.commercebackoffice.admin.dto.AdminResponse;
import com.team1.commercebackoffice.admin.entity.Admin;
import com.team1.commercebackoffice.auth.constant.SessionConst;
import com.team1.commercebackoffice.auth.dto.AdminLoginRequest;
import com.team1.commercebackoffice.auth.dto.AdminSignupRequest;
import com.team1.commercebackoffice.auth.service.AuthService;
import com.team1.commercebackoffice.common.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admins")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AdminResponse>> createAdmin(@Valid @RequestBody AdminSignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED, authService.createAdmin(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AdminResponse>> login(@Valid @RequestBody AdminLoginRequest request,
                                                            HttpServletRequest httpRequest) {
        Admin admin = authService.getLoginAdmin(request);
        HttpSession session = httpRequest.getSession(true);
        session.setMaxInactiveInterval(SessionConst.SESSION_TIMEOUT_SECONDS);
        session.setAttribute(SessionConst.ADMIN_ID, admin.getId());
        session.setAttribute(SessionConst.ADMIN_EMAIL, admin.getEmail());
        session.setAttribute(SessionConst.ADMIN_ROLE, admin.getRole());
        return ResponseEntity.ok(ApiResponse.success(AdminResponse.from(admin)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "로그아웃되었습니다."));
    }
}
