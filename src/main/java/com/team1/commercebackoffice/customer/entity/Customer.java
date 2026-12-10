package com.team1.commercebackoffice.customer.entity;

import com.team1.commercebackoffice.common.entity.BaseTimeEntity;
import com.team1.commercebackoffice.customer.enums.CustomerStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "customers")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Customer extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String customerName;
    private String email;
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private CustomerStatus status;

    public Customer(String customerName, String email, String phoneNumber) {
        this.customerName = customerName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.status = CustomerStatus.ACTIVE;
    }

    public void update(String customerName, String email, String phoneNumber) {
        if (customerName != null) {
            this.customerName = customerName;
        }
        if (email != null) {
            this.email = email;
        }
        if (phoneNumber != null) {
            this.phoneNumber = phoneNumber;
        }
    }

    public void updateStatus(CustomerStatus status) {
        this.status = status;
    }
}
