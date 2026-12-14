package com.team1.commercebackoffice.customer.controller;

import com.team1.commercebackoffice.common.response.ApiResponse;
import com.team1.commercebackoffice.customer.dto.*;
import com.team1.commercebackoffice.customer.enums.CustomerStatus;
import com.team1.commercebackoffice.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    // 고객 추가
    @PostMapping("/customers")
    public ResponseEntity<ApiResponse<CustomerSignupResponse>> save(@Valid @RequestBody CustomerSignupRequest request){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED, customerService.save(request)));
    }

    // 고객 리스트 조회
    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<CustomerPageResponse>> findAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "customerName") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction,
            @RequestParam(required = false) CustomerStatus status) {
        return ResponseEntity.ok(ApiResponse.success(
                customerService.findAll(keyword, page, size, sortBy, direction, status)));
    }

    // 고객 상세 조회
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponse<CustomerGetOneResponse>> findOne(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success(customerService.findOne(customerId)));
    }

    // 고객 정보 수정
    @PutMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponse<CustomerUpdateResponse>> update(@PathVariable Long customerId, @Valid @RequestBody CustomerUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(customerService.update(customerId, request)));
    }

    // 고객 상태 변경
    @PutMapping("/customers/{customerId}/status")
    public ResponseEntity<ApiResponse<CustomerUpdateStatusResponse>> update(@PathVariable Long customerId, @Valid @RequestBody CustomerUpdateStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success(customerService.updateStatus(customerId, request)));
    }

    // 고객 삭제
    @DeleteMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable long customerId) {
        customerService.delete(customerId);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "고객이 삭제되었습니다."));
    }

}
