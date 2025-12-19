package com.example.MealkitCrawling.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

// 데이터 베이스에 저장할 데이터 내용
// 제품 기본 정보, 상세정보, 첫 구매 할인가 내용이 포함됨
@Entity
@Table(name = "mealkit_products")
@Data
public class MealkitProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long productNo;  // 마켓컬리 상품번호 (중복 방지)

    // 기본 정보
    private String name;
    private Integer salesPrice;
    private Integer discountedPrice;
    private Double discountRate;

    // 첫구매 혜택가 (best-price-calc API)
    private Integer firstPurchasePrice;
    private Integer firstPurchaseDiscountRate;

    // 후기 및 이미지
    private String reviewCount;  // String! "999+"
    private String imageUrl;

    // 배송 정보
    private String deliveryType;  // deliveryTypeNames[0]

    // 쿠폰 정보 (첫구매 할인)
    @Column(columnDefinition = "TEXT")
    private String couponInfo;  // stickers -> JSON 저장

    // 상세 정보
    private String sellerName;  // seller_names 판매자
    private String storageType;  // storage_type (냉동/냉장/상온)
    private String salesUnit;  // sales_unit 판매단위
    private String volume;  // volume (중량/용량)

    @Column(columnDefinition = "TEXT")
    private String allergyInfo;  // 알르레기 정보

    @Column(columnDefinition = "TEXT")
    private String expirationInfo;  // 소비기한

    //생성 수정시간
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // 삭제여부
    @Column(nullable = false)
    private Boolean deleted; //기본값 false
    private LocalDateTime deletedAt;  // 삭제된 시간

    // ⭐ Soft Delete용 유틸리티 메서드
    public void softDelete() {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
    }

    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (deleted == null) {
            deleted = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
