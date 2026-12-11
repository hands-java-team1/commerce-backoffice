package com.team1.commercebackoffice.customer.dto;

import com.team1.commercebackoffice.customer.entity.Customer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@AllArgsConstructor
public class CustomerPageResponse {
    private final List<CustomerGetAllResponse> customers;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    public static CustomerPageResponse from(Page<Customer> result) {
        return new CustomerPageResponse(
                result.getContent().stream().map(CustomerGetAllResponse::from).toList(),
                result.getNumber() + 1,
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}