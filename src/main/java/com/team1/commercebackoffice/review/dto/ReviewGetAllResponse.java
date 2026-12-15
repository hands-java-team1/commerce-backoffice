package com.team1.commercebackoffice.review.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ReviewGetAllResponse {
    //전체 조회
    private final Long id;
    private final String orderNumber;
    private final String customerName;
    private final String productName;
    private final Integer rating;
    private final String content;
    private final LocalDateTime createdAt;


    public ReviewGetAllResponse(Long id, String orderNumber, String customerName, String productName, Integer rating, String content, LocalDateTime createdAt) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.productName = productName;
        this.rating = rating;
        this.content = content;
        this.createdAt = createdAt;
    }
}
