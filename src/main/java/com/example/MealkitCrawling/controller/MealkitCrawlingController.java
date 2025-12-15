package com.example.MealkitCrawling.controller;

import com.example.MealkitCrawling.entity.MealkitProduct;
import com.example.MealkitCrawling.service.MealkitCrawlingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crawling")
@RequiredArgsConstructor
public class MealkitCrawlingController {

    private final MealkitCrawlingService crawlingService;

    /**
     * 크롤링 수동 실행
     * GET /api/crawling/start?maxPage=3
     * @param maxPage 크롤링할 최대 페이지 수 (기본값: 9)
     */
    @GetMapping("/start")
    public ResponseEntity<String> startCrawling(
            @RequestParam(required = false, defaultValue = "9") Integer maxPage) {
        try {
            crawlingService.crawlAllMealkits(maxPage);
            return ResponseEntity.ok("크롤링이 완료되었습니다. (총 " + maxPage + "페이지)");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("크롤링 실패: " + e.getMessage());
        }
    }

    /**
     * 모든 활성 상품 조회
     * GET /api/crawling/products
     */
    @GetMapping("/products")
    public ResponseEntity<List<MealkitProduct>> getAllProducts() {
        List<MealkitProduct> products = crawlingService.getAllActiveProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * 특정 상품 삭제 (Soft Delete)
     * DELETE /api/crawling/products/{productNo}
     */
    @DeleteMapping("/products/{productNo}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long productNo) {
        try {
            crawlingService.deleteProduct(productNo);
            return ResponseEntity.ok("상품이 삭제되었습니다: " + productNo);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("삭제 실패: " + e.getMessage());
        }
    }
}
