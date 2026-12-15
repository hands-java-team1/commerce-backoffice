package com.team1.commercebackoffice.review.controller;

import com.team1.commercebackoffice.product.dto.ProductCreateRequest;
import com.team1.commercebackoffice.product.dto.ProductDeleteRequest;
import com.team1.commercebackoffice.product.dto.ProductResponse;
import com.team1.commercebackoffice.review.dto.*;
import com.team1.commercebackoffice.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PutMapping("/reviews")
    public ResponseEntity<ReviewCreateResponse> createReview(
            @RequestBody ReviewCreateRequest request
    ){
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(request));

    }

    @GetMapping("/reviews")
    public ResponseEntity<Page<ReviewGetAllResponse>> getAllReview (
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String productName,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) Integer rating


    ){
        Page<ReviewGetAllResponse> result = reviewService.getAll(
                customerName,
                productName,
                page,
                size,
                sortBy,
                direction,
                rating
        );
       return ResponseEntity.status(HttpStatus.OK).body(result);

    }

    @GetMapping("/reviews/{reviewId}")
    public ResponseEntity<ReviewGetOneResponse> getOneReview(
            @PathVariable Long reviewId
    ){
        ReviewGetOneResponse result = reviewService.getOne(reviewId);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long reviewId
    ){
        reviewService.deleteReview(reviewId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
