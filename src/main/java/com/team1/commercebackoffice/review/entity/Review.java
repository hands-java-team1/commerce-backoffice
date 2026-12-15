package com.team1.commercebackoffice.review.entity;

import com.team1.commercebackoffice.admin.entity.Admin;
import com.team1.commercebackoffice.common.entity.BaseEntity;
import com.team1.commercebackoffice.order.entity.Order;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "reviews")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review extends BaseEntity {
    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private  Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Column(nullable = false)
    private String content;

    @Column(nullable = false)
    private Integer rating;

    public Review(Order order, String content, Integer rating) {
        this.order = order;
        this.content = content;
        this.rating = rating;
    }
}
