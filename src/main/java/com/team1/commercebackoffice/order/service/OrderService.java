package com.team1.commercebackoffice.order.service;

import com.team1.commercebackoffice.admin.entity.Admin;
import com.team1.commercebackoffice.admin.repository.AdminRepository;
import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import com.team1.commercebackoffice.customer.entity.Customer;
import com.team1.commercebackoffice.customer.repository.CustomerRepository;
import com.team1.commercebackoffice.order.dto.*;
import com.team1.commercebackoffice.order.entity.Order;
import com.team1.commercebackoffice.order.enums.OrderStatus;
import com.team1.commercebackoffice.order.repository.OrderRepository;
import com.team1.commercebackoffice.product.entity.Product;
import com.team1.commercebackoffice.product.enums.ProductStatus;
import com.team1.commercebackoffice.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    // TODO: 고객 및 상품 Entity 병합 로직 구현 예정
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final AdminRepository adminRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderCreateResponse orderCreate(OrderCreateRequest request, Long adminId) {
        if (adminId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        Admin admin =  adminRepository.findByIdAndDeletedAtIsNull(adminId).orElseThrow(() -> new ServiceException(ErrorCode.ADMIN_NOT_FOUND));
        Customer customer = customerRepository.findById(request.getCustomerId()).orElseThrow(() -> new ServiceException(ErrorCode.CUSTOMER_NOT_FOUND));
        Product product = productRepository.findById(request.getProductId()).orElseThrow(() -> new ServiceException(ErrorCode.PRODUCT_NOT_FOUND));
        if(product.getStatus() == ProductStatus.SOLD_OUT ){
            throw new ServiceException(ErrorCode.INVALID_REQUEST); // 임시작성 공통에러 추가해주시면 변경하겠습니다.
        }
        if(product.getStock() < request.getOrderQuantity()){
            throw new ServiceException(ErrorCode.INVALID_REQUEST); // 임시작성 공통에러 추가해주시면 변경하겠습니다.
        }
        if(product.getStatus() == ProductStatus.DISCONTINUED){
            throw new ServiceException(ErrorCode.INVALID_REQUEST);// 임시작성 공통에러 추가해주시면 변경하겠습니다.
        }

        String orderNumber = UUID.randomUUID().toString();

        // 주문한 수량 과 가격 계산후 totalPrice 에 저장
        Long totalPrice = product.getPrice() * request.getOrderQuantity();
        // 주문한만큼 재고 차감 후 updateStock 에 변경값 전달
        Integer totalStock = product.getStock() - request.getOrderQuantity().intValue();
        product.updateStock(totalStock);

        Order order = new Order(
                orderNumber,
                request.getOrderQuantity(),
                totalPrice,
                admin,
                customer,
                product
        );
        Order savedOrder = orderRepository.save(order);
        return new OrderCreateResponse(
                savedOrder.getId(),
                savedOrder.getOrderNumber(),
                customer.getId(),
                customer.getCustomerName(),
                product.getId(),
                product.getName(),
                savedOrder.getOrderQuantity(),
                savedOrder.getTotalPrice(),
                savedOrder.getCreatedAt(),
                savedOrder.getStatus(),
                admin.getName()
        );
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


    @Transactional
    public OrderDetailResponse orderStatus(Long orderId, OrderStatusUpdateRequest orderStatus) {
        Order order = orderRepository.findById(orderId).orElseThrow(()-> new ServiceException(ErrorCode.ORDER_NOT_FOUND));

        order.updateStatus(orderStatus.getStatus());
        return getOneOrder(orderId);
    }

    @Transactional
    public OrderDetailResponse orderCancel(Long orderId, OrderCancelRequest request) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ServiceException(ErrorCode.ORDER_NOT_FOUND));
        order.cancelOrder(request.getCancelReason());
        // 취소된 주문에 연결된 상품 정보 조회
        Product product = order.getProduct();
        // 기존 주문 수량만큼 상품 재고 복구 및 상품 상태 자동 변경
        Integer totalStock = product.getStock() + order.getOrderQuantity().intValue();
        product.updateStock(totalStock);
        return getOneOrder(orderId);
    }
}
