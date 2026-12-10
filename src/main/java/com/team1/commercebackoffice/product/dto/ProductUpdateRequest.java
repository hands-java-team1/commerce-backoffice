package com.team1.commercebackoffice.product.dto;

import com.team1.commercebackoffice.product.enums.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ProductUpdateRequest {
    @NotBlank(message = "상품명을 입력해주세요.")
    private String name;

    @NotNull(message = "카테고리를 선택해주세요.")
    private Category category;

    @NotNull(message = "가격을 입력해주세요.")
    private Integer price;
}
