package com.team1.commercebackoffice.product.entity;

import com.team1.commercebackoffice.admin.entity.Admin;
import com.team1.commercebackoffice.common.entity.BaseEntity;
import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.product.enums.ProductStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "product")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Column(nullable = false)
    private Integer price;

    @Column(nullable = false)
    private Integer stock;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductStatus status;

    // TODO: 관리자 담당 코드 병합 후 Admin 연관관계 확인
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private Admin admin;

    // TODO: Service에서 로그인 세션을 통해 등록 관리자 정보 가져오기

    public Product(String name,
                   Category category,
                   Integer price,
                   Integer stock,
                   ProductStatus status,
                   Admin admin) {

        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.status = status;
        this.admin = admin;
    }

    public void update(String name,
                       Category category,
                       Integer price) {

        this.name = name;
        this.category = category;
        this.price = price;
    }

    public void updateStock(Integer stock) {

        this.stock = stock;
        updateStatusByStock();
    }

    private void updateStatusByStock() {

        // 단종 상품은 재고 변경과 관계없이 기존 상태 유지
        if (this.status == ProductStatus.DISCONTINUED) {
            return;
        }

        // 가용 재고에 따라 상품 상태 자동 변경
        if (this.stock <= 0) {
            this.status = ProductStatus.SOLD_OUT;
        } else {
            this.status = ProductStatus.ON_SALE;
        }
    }

    public void updateStatus(ProductStatus status) {
        this.status = status;
    }
}
