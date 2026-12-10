package com.team1.commercebackoffice.order.entity;

import com.team1.commercebackoffice.admin.entity.Admin;
import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import com.team1.commercebackoffice.customer.entity.Customer;
import com.team1.commercebackoffice.order.enums.OrderStatus;
import com.team1.commercebackoffice.product.entity.Product;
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

    public Order(String orderNumber, Long orderQuantity, Long totalPrice, Admin admin, Customer customer, Product product) {
        this.orderNumber = orderNumber;
        this.orderQuantity = orderQuantity;
        this.totalPrice = totalPrice;
        // 주문 생성 시 초기 상태를 배송 준비 중(PREPARING)으로 설정
        this.status = OrderStatus.PREPARING;
        this.admin = admin;
        this.customer = customer;
        this.product = product;
    }

    // 주문 상태는 준비중 → 배송중 → 배송완료 순서로만 변경 가능
    // 배송완료 및 취소된 주문은 상태 변경 불가
    public void updateStatus(OrderStatus orderStatus) {
        if(this.status == OrderStatus.PREPARING && orderStatus != OrderStatus.SHIPPING) {
            throw new ServiceException(ErrorCode.INVALID_ORDER_STATUS);
        }
        if(this.status == OrderStatus.SHIPPING && orderStatus != OrderStatus.DELIVERED) {
            throw new ServiceException(ErrorCode.INVALID_ORDER_STATUS);
        }
        if(this.status == OrderStatus.DELIVERED || this.status == OrderStatus.CANCELLED){
            throw new ServiceException(ErrorCode.INVALID_ORDER_STATUS);
        }
        this.status = orderStatus;
    }

    // 배송 준비 중인 주문만 취소할 수 있으며, 취소 사유를 함께 저장
    public void cancelOrder(String cancelReason) {
        if(this.status == OrderStatus.PREPARING){
            this.status = OrderStatus.CANCELLED;
        }else {
            throw new ServiceException(ErrorCode.INVALID_ORDER_STATUS);
        }
        this.cancelReason = cancelReason;
    }

    // 주문을 등록한 관리자 정보 참조
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private Admin admin;

    // 주문한 고객 정보 참조
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name ="customer_id", nullable = false)
    private Customer customer;

    // 주문한 상품 정보 참조
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name ="product_id", nullable = false)
    private Product product;
}
