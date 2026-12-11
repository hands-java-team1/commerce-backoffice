package com.team1.commercebackoffice.customer.service;

import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import com.team1.commercebackoffice.customer.dto.*;
import com.team1.commercebackoffice.customer.entity.Customer;
import com.team1.commercebackoffice.customer.enums.CustomerStatus;
import com.team1.commercebackoffice.customer.repository.CustomerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;

    // 고객 추가
    @Transactional
    public CustomerSignupResponse save(@Valid CustomerSignupRequest request) {
        Customer customer = new Customer(request.getCustomerName(), request.getEmail(), request.getPhoneNumber());
        Customer savedCustomer = customerRepository.save(customer);
        return new CustomerSignupResponse(savedCustomer.getId(), savedCustomer.getCustomerName(), savedCustomer.getEmail(), savedCustomer.getPhoneNumber(), savedCustomer.getStatus(), savedCustomer.getCreatedAt());
    }

    private static final Set<String> SORT_FIELDS = Set.of("customerName", "email", "createdAt");

    // 고객 리스트 조회
    @Transactional(readOnly = true)
    public CustomerPageResponse findAll(String keyword, int page, int size, String sortBy,
                                        String direction, CustomerStatus status) {
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new ServiceException(ErrorCode.INVALID_SORT_FIELD);
        }

        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        PageRequest pageRequest = PageRequest.of(page - 1, size, sort);

        return CustomerPageResponse.from(customerRepository.search(keyword, status, pageRequest));
    }

    // 고객 상세 조회
    @Transactional(readOnly = true)
    public CustomerGetOneResponse findOne(Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(
                () -> new ServiceException(ErrorCode.CUSTOMER_NOT_FOUND)
        );
        return new CustomerGetOneResponse(customer.getCustomerName(), customer.getEmail(), customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt());
    }

    // 고객 정보 수정
    @Transactional
    public CustomerUpdateResponse update(long customerId, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(
                () -> new ServiceException(ErrorCode.CUSTOMER_NOT_FOUND)
        );
        customer.update(request.getCustomerName(), request.getEmail(), request.getPhoneNumber());
        customerRepository.flush();
        return new CustomerUpdateResponse(customer.getCustomerName(), customer.getEmail(), customer.getPhoneNumber(), customer.getUpdatedAt());
    }

    // 고객 상태 변경
    @Transactional
    public CustomerUpdateStatusResponse updateStatus(long customerId, CustomerUpdateStatusRequest request) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(
                () -> new ServiceException(ErrorCode.CUSTOMER_NOT_FOUND)
        );
        customer.updateStatus(request.getStatus());
        customerRepository.flush();
        return new CustomerUpdateStatusResponse(customer.getCustomerName(), customer.getStatus());
    }

    // 고객 삭제
    @Transactional
    public void delete(long customerId) {
        customerRepository.findById(customerId).orElseThrow(
                () -> new ServiceException(ErrorCode.CUSTOMER_NOT_FOUND)
        );
        customerRepository.deleteById(customerId);
    }
}
