package com.team1.commercebackoffice.customer.repository;

import com.team1.commercebackoffice.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
