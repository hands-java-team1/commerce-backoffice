package com.team1.commercebackoffice.customer.service;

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

import java.util.ArrayList;
import java.util.List;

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

    // 고객 리스트 조회
    @Transactional(readOnly = true)
    public List<CustomerGetAllResponse> findAll() {
        List<Customer> customers = customerRepository.findAll();
        List<CustomerGetAllResponse> dtos = new ArrayList<>();
        for (Customer customer : customers) {
            CustomerGetAllResponse dto = new CustomerGetAllResponse(
                    customer.getId(), customer.getCustomerName(), customer.getEmail(), customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt(), customer.getUpdatedAt()
            );
            dtos.add(dto);
        }
        return dtos;
    }

    // 고객 상세 조회
    @Transactional(readOnly = true)
    public CustomerGetOneResponse findOne(Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 고객입니다.")
        );
        return new CustomerGetOneResponse(customer.getCustomerName(), customer.getEmail(), customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt());
    }

    // 고객 정보 수정
    @Transactional
    public CustomerUpdateResponse update(long customerId, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 고객입니다.")
        );
        customer.update(request.getCustomerName(), request.getEmail(), request.getPhoneNumber());
        customerRepository.flush();
        return new CustomerUpdateResponse(customer.getCustomerName(), customer.getEmail(), customer.getPhoneNumber(), customer.getUpdatedAt());
    }

    // 고객 상태 변경
    @Transactional
    public CustomerUpdateStatusResponse updateStatus(long customerId, CustomerUpdateStatusRequest request) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 고객입니다.")
        );
        customer.updateStatus(request.getStatus());
        customerRepository.flush();
        return new CustomerUpdateStatusResponse(customer.getCustomerName(), customer.getStatus());
    }

    // 고객 삭제
    @Transactional
    public void delete(long customerId) {
        customerRepository.findById(customerId).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 고객입니다.")
        );
        customerRepository.deleteById(customerId);
    }

}
