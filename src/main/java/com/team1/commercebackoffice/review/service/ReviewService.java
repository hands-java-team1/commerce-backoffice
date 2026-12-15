package com.team1.commercebackoffice.review.service;

import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import com.team1.commercebackoffice.order.entity.Order;
import com.team1.commercebackoffice.order.repository.OrderRepository;
import com.team1.commercebackoffice.review.dto.*;
import com.team1.commercebackoffice.review.entity.Review;
import com.team1.commercebackoffice.review.repository.ReviewRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public ReviewCreateResponse create(ReviewCreateRequest request) {

        Order order = orderRepository.findById(request.getOrderId()).orElseThrow
                (() -> new ServiceException(ErrorCode.ORDER_NOT_FOUND));

        Review review = new Review(
                order,
                request.getContent(),
                request.getRating()
        );
        Review savedReview = reviewRepository.save(review);
        return new ReviewCreateResponse(
                savedReview.getId(),
                savedReview.getOrder().getId(),
                savedReview.getContent(),
                savedReview.getRating(),
                savedReview.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<ReviewGetAllResponse> getAll(String customerName,String productName, Integer page, Integer size, String sortBy, String direction, Integer rating) {
        // 기본 정렬 기준
        if (sortBy == null) {
            sortBy = "createdAt";
        }

        // 오름차순, 내림차순 설정
        Sort sort;

        if ("asc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).ascending();
        } else {
            sort = Sort.by(sortBy).descending();
        }

        // 페이징 설정
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        Page<Review> reviews;

        if (customerName != null && !customerName.isBlank()) {
            reviews = reviewRepository.findByOrder_Customer_CustomerNameContaining(customerName, pageable);
        } else if (productName != null && !productName.isBlank()) {
            reviews = reviewRepository.findByOrder_Product_NameContaining(productName, pageable);
        } else if (rating != null) {
            reviews = reviewRepository.findByRating(rating,pageable);
        } else {
            reviews = reviewRepository.findAll(pageable);
        }
        List<ReviewGetAllResponse> dtos = new ArrayList<>();
        for (Review review : reviews) {
            ReviewGetAllResponse dto = new ReviewGetAllResponse(
                    review.getId(),
                    review.getOrder().getOrderNumber(),
                    review.getOrder().getCustomer().getCustomerName(),
                    review.getOrder().getProduct().getName(),
                    review.getRating(),
                    review.getContent(),
                    review.getCreatedAt()
            );
            dtos.add(dto);
        }
        return new PageImpl<>(dtos,pageable,reviews.getTotalElements());
    }

    @Transactional(readOnly = true)
    public ReviewGetOneResponse getOne(Long reviewId) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(
                () -> new ServiceException(ErrorCode.REVIEW_NOT_FOUND));

        return  new ReviewGetOneResponse(
                review.getOrder().getProduct().getName(),
                review.getOrder().getCustomer().getCustomerName(),
                review.getOrder().getCustomer().getEmail(),
                review.getCreatedAt(),
                review.getRating(),
                review.getContent()

        );

    }

    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(
                () -> new ServiceException(ErrorCode.REVIEW_NOT_FOUND));
        reviewRepository.delete(review);

    }
}
