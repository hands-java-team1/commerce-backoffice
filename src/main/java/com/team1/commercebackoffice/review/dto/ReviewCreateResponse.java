package com.team1.commercebackoffice.review.dto;

import com.team1.commercebackoffice.order.entity.Order;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ReviewCreateResponse {
    private final Long id;
    private final Long orderId;
    private final String content;
    private final Integer rating;
    private final LocalDateTime createdAt;


    public ReviewCreateResponse(Long id, Long orderId, String content, Integer rating, LocalDateTime createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.content = content;
        this.rating = rating;
        this.createdAt = createdAt;
    }
}
