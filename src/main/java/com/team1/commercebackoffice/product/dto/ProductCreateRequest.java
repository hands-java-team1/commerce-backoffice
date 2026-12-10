package com.team1.commercebackoffice.product.dto;

import com.team1.commercebackoffice.product.enums.Category;
import com.team1.commercebackoffice.product.enums.ProductStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ProductCreateRequest {
    @NotBlank(message = "상품명을 입력해주세요.")
    private String name;

    @NotNull(message = "카테고리를 선택해주세요.")
    private Category category;

    @NotNull(message = "가격을 입력해주세요.")
    private Integer price;

    @NotNull(message = "재고를 입력해주세요.")
    private Integer stock;

    @NotNull(message = "상품 상태를 선택해주세요.")
    private ProductStatus status;

    // TODO: 등록 관리자 정보는 Service에서 로그인 세션을 통해 가져오기
}
