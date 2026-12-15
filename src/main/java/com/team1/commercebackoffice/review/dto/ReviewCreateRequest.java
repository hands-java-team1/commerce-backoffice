package com.team1.commercebackoffice.review.dto;

import lombok.Getter;

@Getter
public class ReviewCreateRequest {
    private Long orderId;
    private String content;
    private Integer rating;


}
