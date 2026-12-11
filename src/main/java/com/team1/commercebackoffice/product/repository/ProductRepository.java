package com.team1.commercebackoffice.product.repository;

import com.team1.commercebackoffice.product.entity.Product;
import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.product.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product ,Long> {

    // 상품명 검색
    Page<Product> findByNameContaining(String name, Pageable pageable);

    // 카테고리 필터링
    Page<Product> findByCategory(Category category, Pageable pageable);

    // 상품 상태 필터링
    Page<Product> findByStatus(ProductStatus status, Pageable pageable);

}
