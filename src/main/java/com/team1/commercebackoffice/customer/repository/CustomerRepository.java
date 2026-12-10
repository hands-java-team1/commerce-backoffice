package com.team1.commercebackoffice.customer.repository;

import com.team1.commercebackoffice.customer.entity.Customer;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Arrays;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByCustomerName(String keyword, PageRequest pageRequest);
}
