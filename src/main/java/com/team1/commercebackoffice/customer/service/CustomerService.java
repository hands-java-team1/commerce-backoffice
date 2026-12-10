package com.team1.commercebackoffice.customer.service;

import com.team1.commercebackoffice.customer.dto.*;
import com.team1.commercebackoffice.customer.entity.Customer;
import com.team1.commercebackoffice.customer.repository.CustomerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerSignupResponse save(@Valid CustomerSignupRequest request) {
        Customer customer = new Customer(request.getCustomerName(), request.getEmail(), request.getPhoneNumber());
        Customer savedCustomer = customerRepository.save(customer);
        return new CustomerSignupResponse(savedCustomer.getId(), savedCustomer.getCustomerName(), savedCustomer.getEmail(), savedCustomer.getPhoneNumber(), savedCustomer.getStatus(), savedCustomer.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public CustomerGetOneResponse findOne(Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 고객입니다.")
        );
        return new CustomerGetOneResponse(customer.getCustomerName(), customer.getEmail(), customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt());
    }

    @Transactional
    public CustomerUpdateResponse update(long customerId, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 고객입니다.")
        );
        customer.update(request.getCustomerName(), request.getEmail(), request.getPhoneNumber());
        customerRepository.flush();
        return new CustomerUpdateResponse(customer.getCustomerName(), customer.getEmail(), customer.getPhoneNumber(), customer.getUpdatedAt());
    }

    @Transactional
    public void delete(long customerId) {
        customerRepository.findById(customerId).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 고객입니다.")
        );
        customerRepository.deleteById(customerId);
    }
}
