package com.team1.commercebackoffice.customer.controller;

import com.team1.commercebackoffice.customer.dto.*;
import com.team1.commercebackoffice.customer.enums.CustomerStatus;
import com.team1.commercebackoffice.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import com.teamcommercebackoffice.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    // 고객 추가
    @PostMapping("/customers")
    public ResponseEntity<CustomerSignupResponse> save(@Valid @RequestBody CustomerSignupRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.save(request));
    }


    // 고객 리스트 조회
    @GetMapping("/customer")
    public ResponseEntity<List<CustomerGetAllResponse>> findAll(@RequestParam(defaultValue = "customerName") String keyword,
                                                                @RequestParam(defaultValue="1") int page,
                                                                @RequestParam(defaultValue = "10") int size,
                                                                @RequestParam(defaultValue = "customerName") String sortBy,
                                                                @RequestParam(defaultValue = "ASC") String direction,
                                                                @RequestParam(name = "status") CustomerStatus status) {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.findAll(keyword, page, size, sortBy, direction, status));
    }

    // 고객 상세 조회
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<CustomerGetOneResponse> findOne(@PathVariable Long customerId) {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.findOne(customerId));
    }

    // 고객 정보 수정
    @PutMapping("/customers/{customerId}")
    public ResponseEntity<CustomerUpdateResponse> update(@PathVariable long customerId, @RequestBody CustomerUpdateRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.update(customerId, request));
    }

    // 고객 상태 변경
    @PutMapping("/customers/{customerId}/status")
    public ResponseEntity<CustomerUpdateStatusResponse> updateStatus(@PathVariable long customerId, @RequestBody CustomerUpdateStatusRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.updateStatus(customerId, request));
    }

    // 고객 삭제
    @DeleteMapping("/customers/{customerId}")
    public ResponseEntity<Void> delete(@PathVariable long customerId) {
        customerService.delete(customerId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
