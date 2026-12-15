package com.team1.commercebackoffice.order.controller;

import com.team1.commercebackoffice.auth.constant.SessionConst;
import com.team1.commercebackoffice.common.response.ApiResponse;
import com.team1.commercebackoffice.order.dto.*;
import com.team1.commercebackoffice.order.enums.OrderStatus;
import com.team1.commercebackoffice.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    // 주문생성
    @PostMapping("/orders")
    public ResponseEntity<ApiResponse<OrderCreateResponse>> orderCreate(@Valid @RequestBody OrderCreateRequest request,
                                                                        @SessionAttribute(name = SessionConst.ADMIN_ID,required = false) Long adminId){
        OrderCreateResponse orderCreateResponse = orderService.orderCreate(request,adminId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED, orderCreateResponse));
    }

    // 주문 목록 조회
    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<Page<OrderListResponse>>> getAllOrders(@RequestParam(defaultValue = "1") int page,
                                                                             @RequestParam(defaultValue = "10")int size,
                                                                             @RequestParam(defaultValue = "createdAt") String sortBy,
                                                                             @RequestParam(defaultValue = "desc") String direction,
                                                                             @RequestParam(required = false) String keyword,
                                                                             @RequestParam(required = false) OrderStatus status){
        Page<OrderListResponse> orderListResponses = orderService.getAllOrders(page , size, sortBy, direction, keyword , status);
        return ResponseEntity.ok(ApiResponse.success(orderListResponses));
    }

    // 주문 상세 조회
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> getOneOrder(@PathVariable Long orderId){
        OrderDetailResponse orderDetailResponse = orderService.getOneOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success(orderDetailResponse));
    }

    // 주문 상태 변경
    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> orderStatus(@PathVariable Long orderId, @Valid @RequestBody OrderStatusUpdateRequest orderStatus){
        OrderDetailResponse orderDetailResponse = orderService.orderStatus(orderId , orderStatus);
        return ResponseEntity.ok(ApiResponse.success(orderDetailResponse));
    }

    // 주문 취소
    @PutMapping("/orders/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> orderCancel(@PathVariable Long orderId, @Valid @RequestBody OrderCancelRequest request){
        OrderDetailResponse orderDetailResponse = orderService.orderCancel(orderId,request);
        return ResponseEntity.ok(ApiResponse.success(orderDetailResponse));
    }
}
