package com.team1.commercebackoffice.order.service;

import com.team1.commercebackoffice.admin.repository.AdminRepository;
import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import com.team1.commercebackoffice.customer.repository.CustomerRepository;
import com.team1.commercebackoffice.order.dto.*;
import com.team1.commercebackoffice.order.entity.Order;
import com.team1.commercebackoffice.order.enums.OrderStatus;
import com.team1.commercebackoffice.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {
    // TODO: 고객 및 상품 Entity 병합 로직 구현 예정
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final AdminRepository adminRepository;

    public OrderCreateResponse orderCreate(OrderCreateRequest request) {
        return null;

    }

    @Transactional(readOnly = true)
    public Page<OrderListResponse> getAllOrders(int page, int size, String sortBy, String direction, String keyword, OrderStatus status) {
        // 페이지 번호와 페이지당 데이터 개수 검증
        if (page < 1 || size < 1) {
            throw new ServiceException(ErrorCode.INVALID_REQUEST);
        }
        // 허용되지 않은 정렬 기준 요청 시 예외 발생
        if(!sortBy.equals("orderQuantity") && !sortBy.equals("totalPrice") && !sortBy.equals("createdAt")) {
            throw new ServiceException(ErrorCode.INVALID_REQUEST);
        }
        // 오름차순과 내림차순 이외의 정렬 방향 요청 시 예외 발생
        if(!direction.equals("desc") && !direction.equals("asc")){
            throw new ServiceException(ErrorCode.INVALID_REQUEST);
        }
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        Page<Order> order;
        // 검색어가 없으면 전체 조회, 있으면 주문번호 또는 고객명으로 검색
        if (keyword == null || keyword.isBlank()) {
            if (status == null) {
                order = orderRepository.findAll(pageable);
            } else {
                order = orderRepository.findByStatus(status, pageable);
            }
        } else {
            if (status == null) {
                order = orderRepository
                        .findByOrderNumberContainingOrCustomer_CustomerNameContaining(
                                keyword, keyword, pageable);
            } else {
                order = orderRepository
                        .findByStatusAndOrderNumberContainingOrStatusAndCustomer_CustomerNameContaining(
                                status, keyword, status, keyword, pageable);
            }
        }
        Page<OrderListResponse> dtos = order.map(orders -> new OrderListResponse(
                orders.getId(),
                orders.getOrderNumber(),
                orders.getCustomer().getCustomerName(),
                orders.getProduct().getName(),
                orders.getOrderQuantity(),
                orders.getTotalPrice(),
                orders.getCreatedAt(),
                orders.getStatus(),
                orders.getAdmin() == null ? null : orders.getAdmin().getName()
        ));
        return dtos;
    }

    // 주문상세조회
    @Transactional(readOnly = true)
    public OrderDetailResponse getOneOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new ServiceException(ErrorCode.ORDER_NOT_FOUND));

        return new  OrderDetailResponse(
                orderId,
                order.getOrderNumber(),
                order.getCustomer().getCustomerName(),
                order.getCustomer().getEmail(),
                order.getProduct().getName(),
                order.getOrderQuantity(),
                order.getTotalPrice(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getAdmin() == null ? null : order.getAdmin().getName(),
                order.getAdmin() == null ? null : order.getAdmin().getEmail(),
                order.getAdmin() == null ? null : order.getAdmin().getRole()
        );
    }



    public OrderDetailResponse orderStatus(Long orderId, OrderStatusUpdateRequest orderStatus) {
        return null;
    }

    public OrderDetailResponse orderCancel(Long orderId, OrderCancelRequest request) {
        return null;
    }
}
