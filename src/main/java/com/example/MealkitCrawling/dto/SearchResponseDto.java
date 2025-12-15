package com.example.MealkitCrawling.dto;

import lombok.Data;

import java.util.List;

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
