package com.team1.commercebackoffice.order.entity;

import com.team1.commercebackoffice.order.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;


@Getter
@Entity
@Table(name = "orders")
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String orderNumber;
    @Column(nullable = false)
    private Long orderQuantity;
    @Column(nullable = false)
    private Long totalPrice;
    @CreatedDate
    @Column(nullable = false)
    private LocalDateTime createdAt;
    // 주문상태를 문자열로 저장하는 어노테이션.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;
    private String cancelReason;

    public Order(String orderNumber, Long orderQuantity, Long totalPrice) {
        this.orderNumber = orderNumber;
        this.orderQuantity = orderQuantity;
        this.totalPrice = totalPrice;
        // 주문 생성 시 초기 상태를 배송 준비 중(PREPARING)으로 설정
        this.status = OrderStatus.PREPARING;
    }
}
