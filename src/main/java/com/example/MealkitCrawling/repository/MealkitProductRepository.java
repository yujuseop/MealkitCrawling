package com.example.MealkitCrawling.repository;

import com.example.MealkitCrawling.entity.MealkitProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealkitProductRepository extends JpaRepository<MealkitProduct, Long> {

    // 삭제되지않은 상품만 조회
    List<MealkitProduct> findByDeletedFalse();

    // 상품번호로 조회(삭제여부 무관)
    List<MealkitProduct> findByProductNo(Long productNo);

    // 삭제되지않은 상품만 조회
    List<MealkitProduct> findByProductNoAndDeletedFalse(Long productNo);

    // 이미 존재하는 상품인지 확인
    boolean existsByProductNo(Long productNo);

}

// JPA 쿼리 메서드 작성법
// [동작키워드] + By + [필드명] + [조건키워드]