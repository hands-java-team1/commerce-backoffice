package com.team1.commercebackoffice.review.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ReviewGetOneResponse {
    private final String customerName;
    private final String email;
    private final String productName;
    private final Integer rating;
    private final String content;
    private final LocalDateTime createdAt;



    //상세 조회
    public ReviewGetOneResponse(String productName, String customerName, String email, LocalDateTime createdAt, Integer rating, String content){
        this.productName = productName;
        this.customerName = customerName;
        this.email = email;
        this.createdAt = createdAt;
        this.rating = rating;
        this.content = content;

    }
}
