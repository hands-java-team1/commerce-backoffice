package com.team1.commercebackoffice.product.repository;

import com.team1.commercebackoffice.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product ,Long> {

    // TODO: 상품명 검색 기능 구현
    // TODO: 카테고리 및 상태 필터링 기능 구현
}
