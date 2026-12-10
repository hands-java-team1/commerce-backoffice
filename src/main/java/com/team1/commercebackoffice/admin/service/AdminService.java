package com.team1.commercebackoffice.admin.service;

import com.team1.commercebackoffice.admin.dto.*;
import com.team1.commercebackoffice.admin.entity.Admin;
import com.team1.commercebackoffice.admin.enums.AdminRole;
import com.team1.commercebackoffice.admin.enums.AdminStatus;
import com.team1.commercebackoffice.admin.repository.AdminRepository;
import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final Set<String> SORTABLE_FIELDS =
            Set.of("createdAt", "name", "email", "role", "status", "approvedAt");
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final int MAX_PAGE_SIZE = 100;

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public AdminListResponse getAdmins(String keyword, AdminRole role, AdminStatus status,
                                       int page, int size, String sortBy, String direction) {
        // 허용되지 않은 정렬 필드/방향은 기본값으로 대체해 오류를 방지한다.
        String sortField = SORTABLE_FIELDS.contains(sortBy) ? sortBy : DEFAULT_SORT_BY;
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        int pageIndex = Math.max(page, 1) - 1;
        int pageSize = size < 1 ? 10 : Math.min(size, MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(sortDirection, sortField));

        Specification<Admin> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isNull(root.get("deletedAt")));
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("email")), like)));
            }
            if (role != null) {
                predicates.add(cb.equal(root.get("role"), role));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Admin> result = adminRepository.findAll(spec, pageable);
        return AdminListResponse.from(result);
    }

    @Transactional(readOnly = true)
    public AdminResponse getAdmin(Long adminId) {
        return AdminResponse.from(findAdmin(adminId));
    }

    @Transactional
    public AdminResponse updateAdmin(Long adminId, AdminUpdateRequest request) {
        Admin admin = findAdmin(adminId);
        if (!admin.getEmail().equals(request.getEmail())
                && adminRepository.existsByEmail(request.getEmail())) {
            throw new ServiceException(ErrorCode.DUPLICATE_EMAIL);
        }
        admin.updateInfo(request.getName(), request.getEmail(), request.getPhone());
        return AdminResponse.from(admin);
    }

    @Transactional
    public AdminResponse updateAdminRole(Long adminId, AdminRoleUpdateRequest request) {
        Admin admin = findAdmin(adminId);
        admin.changeRole(request.getRole());
        return AdminResponse.from(admin);
    }

    @Transactional
    public AdminResponse updateAdminStatus(Long adminId, AdminStatusUpdateRequest request) {
        Admin admin = findAdmin(adminId);
        admin.changeStatus(request.getStatus());
        return AdminResponse.from(admin);
    }

    @Transactional
    public void deleteAdmin(Long adminId) {
        findAdmin(adminId).softDelete();
    }

    @Transactional
    public AdminResponse updateAdminApprove(Long adminId) {
        Admin admin = findAdmin(adminId);
        validatePending(admin);
        admin.approve();
        return AdminResponse.from(admin);
    }

    @Transactional
    public AdminResponse updateAdminReject(Long adminId, AdminRejectRequest request) {
        Admin admin = findAdmin(adminId);
        validatePending(admin);
        admin.reject(request.getRejectReason());
        return AdminResponse.from(admin);
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(Long adminId) {
        return toProfileResponse(findAdmin(adminId));
    }

    @Transactional
    public ProfileResponse updateProfile(Long adminId, ProfileUpdateRequest request) {
        Admin admin = findAdmin(adminId);
        // 본인의 현재 이메일과 같으면 중복 검사를 건너뛴다.
        if (!admin.getEmail().equals(request.getEmail())
                && adminRepository.existsByEmail(request.getEmail())) {
            throw new ServiceException(ErrorCode.DUPLICATE_EMAIL);
        }
        admin.updateInfo(request.getName(), request.getEmail(), request.getPhoneNumber());
        return toProfileResponse(admin);
    }

    @Transactional
    public void updatePassword(Long adminId, PasswordUpdateRequest request) {
        Admin admin = findAdmin(adminId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), admin.getPassword())) {
            throw new ServiceException(ErrorCode.INVALID_CURRENT_PASSWORD);
        }
        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new ServiceException(ErrorCode.SAME_PASSWORD);
        }
        admin.changePassword(passwordEncoder.encode(request.getNewPassword()));
    }

    private ProfileResponse toProfileResponse(Admin admin) {
        return new ProfileResponse(admin.getName(), admin.getEmail(), admin.getPhone());
    }

    private Admin findAdmin(Long adminId) {
        return adminRepository.findByIdAndDeletedAtIsNull(adminId)
                .orElseThrow(() -> new ServiceException(ErrorCode.ADMIN_NOT_FOUND));
    }

    private void validatePending(Admin admin) {
        if (admin.getStatus() != AdminStatus.PENDING) {
            throw new ServiceException(ErrorCode.ADMIN_NOT_PENDING);
        }
    }
}
