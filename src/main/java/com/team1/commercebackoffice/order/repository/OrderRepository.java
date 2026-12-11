package com.team1.commercebackoffice.order.repository;

import com.team1.commercebackoffice.order.entity.Order;
import com.team1.commercebackoffice.order.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
