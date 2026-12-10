package com.team1.commercebackoffice.product;

import com.team1.commercebackoffice.product.dto.ProductCreateRequest;
import com.team1.commercebackoffice.product.dto.ProductCreateResponse;
import com.team1.commercebackoffice.product.dto.ProductResponse;
import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.product.enums.ProductStatus;
import com.team1.commercebackoffice.product.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;


    @Transactional
    public ProductCreateResponse create(@Valid ProductCreateRequest request) {
        return null;
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long prdouctId) {
        return null;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts(String name, Integer page, Integer size, String sortBy, String direction, Category category, ProductStatus status) {
        return null;
    }
}
