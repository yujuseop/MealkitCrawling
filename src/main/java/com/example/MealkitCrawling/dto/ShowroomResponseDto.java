package com.example.MealkitCrawling.dto;

import lombok.Data;

import java.util.List;


// 제품 상세정보 데이터
// 제품 상세정보 페이지에서 가져옴
@Data
public class ShowroomResponseDto {
    private Boolean success;
    private ShowroomData data;

    @Data
    public static class ShowroomData {
        private Long no;
        private String name;
        private List<String> sellerNames;  // 판매자
        private String storageType;  // 포장타입 (냉동/냉장/상온)
        private String salesUnit;  // 판매단위
        private String volume;  // 중량/용량
        private String allergy;  // 알레르기 정보
        private String expirationDate;  // 소비기한 정보
    }
}

// JSON 예시
/*
{
  "data": {
    "no": 1000231908,
    "name": "[전주 베테랑] 즉석우동 2인분",
    "short_description": "노하우가 담긴 간결한 맛",
    "is_sold_out": false,
    "is_low_stock": false,
    "stock_threshold": 10,
    "sold_out_text": "",
    "not_sales_text": "",
    "extra_infos": [],
    "delivery_type_names": [
      "샛별배송"
    ],
    "delivery_type_infos": [
      {
        "type": "DAWN",
        "description": "샛별배송",
        "guide": "23시 전 주문 시 수도권/충청 내일 아침 7시 전 도착\n(그 외 지역 아침 8시 전 도착)",
        "shortDescription": "샛별배송"
      }
    ],
    "is_reservable": false,
    "reservation_possible_dates": null,
    "base_price": 8900,
    "retail_price": 8900,
    "discounted_price": 6230,
    "discount_rate": 30,
    "is_expected_point": false,
    "expected_point": 0,
    "expected_point_ratio": 0,
    "is_direct_order": false,
    "direct_order_type": "DEFAULT",
    "normal_order_policy": {
      "direct_order_type": "DEFAULT"
    },
    "gift_order_policy": {
      "direct_order_type": "SINGLE_DIRECT_ORDER"
    },
    "min_ea": 1,
    "max_ea": null,
    "can_restock_notify": true,
    "is_multiple_price": false,
    "main_image_url": "https://product-image.kurly.com/product/image/a0c71f3f-21f0-48f9-815b-22d62acddde1.jpg",
    "share_image_url": "https://product-image.kurly.com/product/image/7106b351-77a4-46bd-b24e-e07d2da55653.jpg",
    "product_vertical_large_url": "https://product-image.kurly.com/hdims/resize/%5E%3E720x%3E936/cropcenter/720x936/quality/85/src/product/image/a0c71f3f-21f0-48f9-815b-22d62acddde1.jpg",
    "product_vertical_small_url": "https://product-image.kurly.com/hdims/resize/%5E%3E120x%3E156/cropcenter/120x156/quality/85/src/product/image/a0c71f3f-21f0-48f9-815b-22d62acddde1.jpg",
    "product_horizontal_large_url": "https://product-image.kurly.com/hdims/resize/%5E%3E800x%3E400/cropcenter/800x400/quality/85/src/product/image/7106b351-77a4-46bd-b24e-e07d2da55653.jpg",
    "original_image_url": "https://product-image.kurly.com/product/image/a0c71f3f-21f0-48f9-815b-22d62acddde1.jpg",
    "legacy_promotion": null,
    "is_purchase_status": true,
    "is_giftable": false,
    "is_only_adult": false,
    "is_group_product": false,
    "group_products": {
      "group_keys": [],
      "group_members": []
    },
    "product_notice": [
      {
        "deal_product_no": null,
        "deal_product_name": null,
 */