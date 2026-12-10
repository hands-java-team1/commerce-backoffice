package com.team1.commercebackoffice.order.service;

import com.team1.commercebackoffice.order.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {
    // TODO: 고객 및 상품 Entity 병합 로직 구현 예정

    public OrderCreateResponse orderCreate(OrderCreateRequest request) {
        return null;

    }

    public Page<OrderListResponse> getAllOrders(int page, int size) {
        return null;
    }

    public OrderDetailResponse getOneOrder(Long orderId) {
        return null;
    }

    public OrderDetailResponse orderStatus(Long orderId, OrderStatusUpdateRequest orderStatus) {
        return null;
    }

    public OrderDetailResponse orderCancel(Long orderId, OrderCancelRequest request) {
        return null;
    }
}
