package com.example.MealkitCrawling.dto;

import lombok.Data;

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
