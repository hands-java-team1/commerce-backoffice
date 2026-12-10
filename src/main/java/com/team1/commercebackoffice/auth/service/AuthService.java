package com.team1.commercebackoffice.auth.service;

import com.team1.commercebackoffice.admin.dto.AdminResponse;
import com.team1.commercebackoffice.admin.entity.Admin;
import com.team1.commercebackoffice.admin.repository.AdminRepository;
import com.team1.commercebackoffice.auth.dto.AdminLoginRequest;
import com.team1.commercebackoffice.auth.dto.AdminSignupRequest;
import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AdminResponse createAdmin(AdminSignupRequest request) {
        if (adminRepository.existsByEmail(request.getEmail())) {
            throw new ServiceException(ErrorCode.DUPLICATE_EMAIL);
        }
        Admin admin = Admin.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(request.getRole())
                .build();
        return AdminResponse.from(adminRepository.save(admin));
    }

    @Transactional(readOnly = true)
    public Admin getLoginAdmin(AdminLoginRequest request) {
        // 이메일/비밀번호 오류는 동일 메시지로 응답해 계정 존재 여부 노출을 막는다.
        Admin admin = adminRepository.findByEmail(request.getEmail())
                .filter(a -> !a.isDeleted())
                .filter(a -> passwordEncoder.matches(request.getPassword(), a.getPassword()))
                .orElseThrow(() -> new ServiceException(ErrorCode.INVALID_CREDENTIALS));

        switch (admin.getStatus()) {
            case PENDING -> throw new ServiceException(ErrorCode.ADMIN_PENDING);
            case REJECTED -> throw new ServiceException(ErrorCode.ADMIN_REJECTED);
            case SUSPENDED -> throw new ServiceException(ErrorCode.ADMIN_SUSPENDED);
            case INACTIVE -> throw new ServiceException(ErrorCode.ADMIN_INACTIVE);
            case ACTIVE -> {
            }
        }
        return admin;
    }
}
