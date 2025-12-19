package com.example.MealkitCrawling.dto;

import lombok.Data;


// 제품 첫 구매 할인가 데이터
// 제품 상세정보 페이지에서 가져옴
@Data
public class BestPriceResponseDto {
    private Boolean success;
    private BestPriceData data;

    @Data
    public static class BestPriceData {
        private Integer bestPrice;  // 첫구매 최대 혜택가
        private Integer bestDiscountRate;  // 할인율
        private String benefitTarget;  // "first_purchase"
    }
}

// JSON 예시
/*
{
    "success": true,
    "message": null,
    "data": {
        "bestPrice": 3115,
        "bestDiscountRate": 65,
        "benefitTarget": "FIRST_ORDER",
        "benefits": [
            {
                "type": "COUPON",
                "name": "첫구매 쿠폰",
                "value": "-3,115원"
            }
        ],
 */