package com.team1.commercebackoffice.product.dto;

import lombok.Getter;

@Getter
public class ProductDeleteRequest {
    // TODO: 상품 삭제 시 별도의 요청 데이터가 필요한지 확인
    // 상품 ID는 PathVariable로 전달받을 예정
    // 관리자 인증은 세션을 통해 처리할 예정
}
