package com.team1.commercebackoffice.customer.dto;

import com.team1.commercebackoffice.customer.entity.Customer;
import com.team1.commercebackoffice.customer.enums.CustomerStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CustomerGetAllResponse {
    private final Long id;
    private final String customerName;
    private final String email;
    private final String phoneNumber;
    private final CustomerStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public static CustomerGetAllResponse from(Customer customer) {
        return new CustomerGetAllResponse(
                customer.getId(), customer.getCustomerName(), customer.getEmail(), customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt(), customer.getUpdatedAt()
        );
    }
}
