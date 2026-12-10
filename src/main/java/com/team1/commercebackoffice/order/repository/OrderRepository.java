package com.team1.commercebackoffice.order.repository;

import com.team1.commercebackoffice.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
