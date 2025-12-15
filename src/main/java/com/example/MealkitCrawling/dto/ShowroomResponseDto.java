package com.example.MealkitCrawling.dto;

import lombok.Data;

import java.util.List;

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
