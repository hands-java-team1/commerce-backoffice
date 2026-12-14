package com.team1.commercebackoffice.customer.service;

import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import com.team1.commercebackoffice.customer.dto.*;
import com.team1.commercebackoffice.customer.entity.Customer;
import com.team1.commercebackoffice.customer.enums.CustomerStatus;
import com.team1.commercebackoffice.customer.repository.CustomerRepository;
import com.team1.commercebackoffice.order.entity.Order;
import com.team1.commercebackoffice.order.enums.OrderStatus;
import com.team1.commercebackoffice.order.repository.OrderRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;

    // 도전과제: 고객 조회 데이터 확장(주문 기반 집계 정보)
    private final OrderRepository orderRepository;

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
    public CustomerPageResponse findAll(String keyword, int page, int size, String sortBy, String direction, CustomerStatus status) {
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new ServiceException(ErrorCode.INVALID_SORT_FIELD);
        }
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        PageRequest pageRequest = PageRequest.of(page - 1, size, sort);

        // 도전과제: 고객 조회 데이터 확장(주문 기반 집계 정보)
        Page<Customer> result = customerRepository.search(keyword, status, pageRequest);
        List<Customer> customers = result.getContent();
        List<CustomerGetAllResponse> customerGetAllResponses = new ArrayList<>();
        for(Customer customer : customers) {
            List<Order> orders = orderRepository.findAllByCustomer(customer);
            long totalPrice =0;
            long totalOrders =0;
            for(Order order : orders) {
                totalPrice += order.getTotalPrice();
                if(order.getStatus() != OrderStatus.CANCELLED) {
                    totalOrders++;
                }
            }
            CustomerGetAllResponse dto = CustomerGetAllResponse.from(customer, totalOrders, totalPrice);
            customerGetAllResponses.add(dto);
        }
        return CustomerPageResponse.from(customerGetAllResponses, result);
    }

    // 고객 상세 조회
    @Transactional(readOnly = true)
    public CustomerGetOneResponse findOne(Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(
                () -> new ServiceException(ErrorCode.CUSTOMER_NOT_FOUND)
        );

        // 도전과제: 고객 조회 데이터 확장(주문 기반 집계 정보)
        List<Order> orders = orderRepository.findAllByCustomer(customer);
        long totalPrice =0;
        long totalOrders =0;
        for(Order order : orders) {
            totalPrice += order.getTotalPrice();
            if(order.getStatus() != OrderStatus.CANCELLED) {
                totalOrders++;
            }
        }
        return new CustomerGetOneResponse(customer.getCustomerName(), customer.getEmail(), customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt(), totalOrders, totalPrice);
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
