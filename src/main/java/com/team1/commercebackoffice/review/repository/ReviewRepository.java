package com.team1.commercebackoffice.review.repository;

import com.team1.commercebackoffice.customer.entity.Customer;
import com.team1.commercebackoffice.product.entity.Product;
import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review,Long> {
    // 상품명 검색
    Page<Review> findByOrder_Product_NameContaining(String name, Pageable pageable);

    // 고객명 검색
    Page<Review> findByOrder_Customer_CustomerNameContaining(String customerName, Pageable pageable);
    //평점 필터링
    Page<Review> findByRating(Integer rating, Pageable pageable);
}
