package com.example.MealkitCrawling.dto;

import lombok.Data;

import java.util.List;

// 제품의 기본정보 데이터
// 밀키트 검색 페이지에서 가져옴
@Data
public class SearchResponseDto {
    private Boolean success;
    private SearchData data;
    private Meta meta;

    @Data
    public static class SearchData {
        private List<ListSection> listSections;
    }

    @Data
    public static class ListSection {
        private ListSectionData data;
    }

    @Data
    public static class ListSectionData {
        private List<ProductItem> items;
    }

    @Data
    public static class ProductItem {
        private Long no;
        private String name;
        private Integer salesPrice;
        private Integer discountedPrice;
        private Double discountRate;
        private String reviewCount;  // String 타입! "999+"
        private String listImageUrl;
        private List<String> deliveryTypeNames;
    }

    @Data
    public static class Meta {
        private Pagination pagination;
    }

    @Data
    public static class Pagination {
        private Integer total;
        private Integer totalPages;
        private Integer currentPage;
    }
}

// JSON 예시
/*
{
  "success": true,
  "message": null,
  "data": {
    "topSections": [],
    "listSections": [
      {
        "view": {
          "sectionCode": "PRODUCT_LIST",
          "version": "v1"
        },
        "data": {
          "items": [
            {
              "no": 1000231908,
              "name": "[전주 베테랑] 즉석우동 2인분",
              "shortDescription": "노하우가 담긴 간결한 맛",
              "listImageUrl": "https://product-image.kurly.com/product/image/a0c71f3f-21f0-48f9-815b-22d62acddde1.jpg",
              "productVerticalMediumUrl": "https://product-image.kurly.com/hdims/resize/%5E%3E360x%3E468/cropcenter/360x468/quality/85/src/product/image/a0c71f3f-21f0-48f9-815b-22d62acddde1.jpg",
              "salesPrice": 8900,
              "discountedPrice": 6230,
              "discountRate": 30,
              "isBuyNow": false,
              "isPurchaseStatus": true,
              "isGiftable": false,
              "isSoldOut": false,
              "soldOutTitle": "Coming Soon",
              "soldOutText": "",
              "isOnlyAdult": false,
              "tags": [
                {
                  "code": "1",
                  "name": "Kurly Only",
                  "type": "KURLY_ONLY"
                }
              ],
              "isMultiplePrice": false,
              "groupProduct": {
                "isGroup": false,
                "isNotRepresentative": false
              },
              "productStatus": {
                "indirect": "BUY_POSSIBLE",
                "direct": "BUY_POSSIBLE"
              },
              "notPurchaseMessage": "Coming Soon",
              "deliveryTypeNames": [
                "샛별배송"
              ],
              "deliveryTypeInfos": [
                {
                  "type": "DAWN",
                  "description": "샛별배송"
                }
              ],
              .........
 */