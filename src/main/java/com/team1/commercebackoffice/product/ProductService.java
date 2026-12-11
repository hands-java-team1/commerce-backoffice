package com.team1.commercebackoffice.product;

import ch.qos.logback.core.spi.ErrorCodes;
import com.team1.commercebackoffice.admin.entity.Admin;
import com.team1.commercebackoffice.admin.repository.AdminRepository;
import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import com.team1.commercebackoffice.product.dto.*;
import com.team1.commercebackoffice.product.entity.Product;
import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.product.enums.ProductStatus;
import com.team1.commercebackoffice.product.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final AdminRepository adminRepository;

    @Transactional
    public ProductCreateResponse create(@Valid ProductCreateRequest request, Long adminId) {

        Admin admin = adminRepository.findByIdAndDeletedAtIsNull(adminId)
                .orElseThrow(() -> new ServiceException(ErrorCode.ADMIN_NOT_FOUND));
       Product product = new Product(
               request.getName(),
               request.getCategory(),
               request.getPrice(),
               request.getStock(),
               request.getStatus(),
               admin
       );
       Product savedProduct = productRepository.save(product);
       return new ProductCreateResponse(
               savedProduct.getId(),
               savedProduct.getName(),
               savedProduct.getCategory(),
               savedProduct.getPrice(),
               savedProduct.getStock(),
               savedProduct.getStatus(),
               savedProduct.getCreatedAt()
       );
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ServiceException(ErrorCode.PRODUCT_NOT_FOUND));
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getStock(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getAdmin().getName(),
                product.getAdmin().getEmail()
        );
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(String name, Integer page, Integer size, String sortBy, String direction, Category category, ProductStatus status) {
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

        // 상품 검색 및 필터링
        Page<Product> products;

        if (name != null && !name.isBlank()) {
            products = productRepository.findByNameContaining(name, pageable);
        } else if (category != null) {
            products = productRepository.findByCategory(category, pageable);
        } else if (status != null) {
            products = productRepository.findByStatus(status, pageable);
        } else {
            products = productRepository.findAll(pageable);
        }

        // Entity를 DTO로 변환
        List<ProductResponse> dtos = new ArrayList<>();

        for (Product product : products) {
            ProductResponse dto = new ProductResponse(
                    product.getId(),
                    product.getName(),
                    product.getCategory(),
                    product.getPrice(),
                    product.getStock(),
                    product.getStatus(),
                    product.getCreatedAt(),
                    product.getAdmin().getName(),
                    product.getAdmin().getEmail()
            );

            dtos.add(dto);
        }

        // 상품 목록과 페이징 정보 반환
        return new PageImpl<>(dtos, pageable, products.getTotalElements());
    }

    @Transactional
    public ProductUpdateResponse updateProduct(Long productId, @Valid ProductUpdateRequest request) {
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ServiceException(ErrorCode.PRODUCT_NOT_FOUND));
        product.update(
                request.getName(),
                request.getCategory(),
                request.getPrice()
        );

        return new ProductUpdateResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice()
        );
    }

    @Transactional
    public ProductStockUpdateResponse updateStock(Long productId, @Valid ProductStockUpdateRequest request) {
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ServiceException(ErrorCode.PRODUCT_NOT_FOUND));
        product.updateStock(request.getStock());
        return new ProductStockUpdateResponse(
          product.getId(),
          product.getStock(),
          product.getStatus()
        );
    }

    @Transactional
    public ProductStatusUpdateResponse updateStatus(Long productId, @Valid ProductStatusUpdateRequest request) {
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ServiceException(ErrorCode.PRODUCT_NOT_FOUND));
        product.updateStatus(request.getStatus());
        return  new ProductStatusUpdateResponse(
                product.getId(),
                product.getStatus()
        );
    }

    @Transactional
    public void deleteProduct(Long productId, @Valid ProductDeleteRequest request) {
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ServiceException(ErrorCode.PRODUCT_NOT_FOUND));
        productRepository.delete(product);
    }



}
