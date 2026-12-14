package com.team1.commercebackoffice.order.repository;

import com.team1.commercebackoffice.customer.entity.Customer;
import com.team1.commercebackoffice.order.entity.Order;
import com.team1.commercebackoffice.order.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByOrderNumberContainingOrCustomer_CustomerNameContaining(
            String orderNumber, String customerName, Pageable pageable
    );

    Page<Order> findByStatus(
            OrderStatus status, Pageable pageable
    );

    Page<Order> findByStatusAndOrderNumberContainingOrStatusAndCustomer_CustomerNameContaining(
            OrderStatus orderNumberStatus, String orderNumber,
            OrderStatus customerNameStatus, String customerName,
            Pageable pageable
    );

    // 도전과제: 고객 조회 데이터 확장(주문 기반 집계 정보)
    List<Order> findAllByCustomer(Customer customer);
}
