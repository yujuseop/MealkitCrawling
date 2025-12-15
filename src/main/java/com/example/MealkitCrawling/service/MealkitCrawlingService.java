package com.example.MealkitCrawling.service;

import com.example.MealkitCrawling.dto.BestPriceResponseDto;
import com.example.MealkitCrawling.dto.SearchResponseDto;
import com.example.MealkitCrawling.dto.ShowroomResponseDto;
import com.example.MealkitCrawling.entity.MealkitProduct;
import com.example.MealkitCrawling.repository.MealkitProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class MealkitCrawlingService {

    private final MealkitProductRepository repository;
    private final RestTemplate restTemplate;

    // API 엔드포인트
    private static final String SEARCH_API = "https://api.kurly.com/search/v4/sites/market/normal-search?keyword=밀키트&page=";
    private static final String SHOWROOM_API = "https://api.kurly.com/showroom/v2/products/";
    private static final String BEST_PRICE_API = "https://api.kurly.com/best-price-calc/v3/product/";

    /**
     * 전체 밀키트 크롤링 실행
     * @param maxPage 크롤링할 최대 페이지 수 (기본값: 9)
     */
    public void crawlAllMealkits(Integer maxPage) {
        // maxPage가 null이면 기본값 9 사용
        int pages = (maxPage != null && maxPage > 0) ? maxPage : 9;

        log.info("=== 밀키트 크롤링 시작 ({}페이지) ===", pages);

        // Step 1: 검색 API에서 상품 ID 수집
        Map<Long, SearchResponseDto.ProductItem> productItems = collectProductIds(pages);
        log.info("총 {}개의 상품을 찾았습니다.", productItems.size());

        // Step 2: 각 상품 상세 정보 크롤링
        int successCount = 0;
        int failCount = 0;

        for (Map.Entry<Long, SearchResponseDto.ProductItem> entry : productItems.entrySet()) {
            Long productNo = entry.getKey();
            SearchResponseDto.ProductItem item = entry.getValue();
            try {
                crawlAndSaveProduct(productNo, item);
                successCount++;
                log.info("[{}/{}] 상품 {} 크롤링 완료", successCount + failCount, productItems.size(), productNo);

                // Rate limiting (1-2초 대기)
                Thread.sleep(1500);
            } catch (Exception e) {
                failCount++;
                log.error("상품 {} 크롤링 실패: {}", productNo, e.getMessage());
            }
        }

        log.info("=== 크롤링 완료 === 성공: {}, 실패: {}", successCount, failCount);
    }

    /**
     * Step 1: 검색 API에서 모든 상품 ID 수집
     * @param maxPage 크롤링할 최대 페이지 수
     */
    private Map<Long, SearchResponseDto.ProductItem> collectProductIds(int maxPage) {
        Map<Long, SearchResponseDto.ProductItem> productItems = new HashMap<>();

        // 1~maxPage 페이지 순회
        for (int page = 1; page <= maxPage; page++) {
            try {
                String url = SEARCH_API + page;
                log.info("검색 API 호출 중: 페이지 {}", page);

                SearchResponseDto response = restTemplate.getForObject(url, SearchResponseDto.class);

                if (response != null && response.getData() != null
                    && response.getData().getListSections() != null
                    && !response.getData().getListSections().isEmpty()) {

                    // listSections의 첫 번째 섹션에서 상품 목록 추출
                    response.getData().getListSections().get(0).getData().getItems().forEach(item -> {
                        if (item.getNo() != null) {
                            productItems.put(item.getNo(), item);
                        }
                    });
                }

                Thread.sleep(1000);  // 페이지 간 1초 대기
            } catch (Exception e) {
                log.error("검색 API 페이지 {} 호출 실패: {}", page, e.getMessage());
            }
        }

        return productItems;
    }

    /**
     * Step 2: 개별 상품 크롤링 및 저장
     */
    private void crawlAndSaveProduct(Long productNo, SearchResponseDto.ProductItem item) {
        // 이미 존재하는 상품인지 확인
        List<MealkitProduct> existingProducts = repository.findByProductNo(productNo);

        if (!existingProducts.isEmpty()) {
            MealkitProduct product = existingProducts.get(0);

            // 삭제된 상품이면 복구
            if (product.getDeleted()) {
                product.restore();
                log.info("상품 {} 복구됨", productNo);
            }

            // 기존 상품 정보 업데이트
            updateProductInfo(product, productNo, item);
            repository.save(product);
        } else {
            // 새 상품 생성
            MealkitProduct newProduct = createNewProduct(productNo, item);
            repository.save(newProduct);
        }
    }

    /**
     * 새 상품 생성
     * @param productNo 상품 번호
     * @param item 검색 API에서 가져온 상품 기본 정보
     * @return 생성된 상품 엔티티
     */
    private MealkitProduct createNewProduct(Long productNo, SearchResponseDto.ProductItem item) {
        MealkitProduct product = new MealkitProduct();
        product.setProductNo(productNo);

        // Step 1: 검색 API 데이터 저장 (기본 정보)
        if (item != null) {
            product.setName(item.getName());
            product.setSalesPrice(item.getSalesPrice());
            product.setDiscountedPrice(item.getDiscountedPrice());
            product.setDiscountRate(item.getDiscountRate());
            product.setReviewCount(item.getReviewCount());
            product.setImageUrl(item.getListImageUrl());

            // 배송 타입 (배열의 첫 번째 값)
            if (item.getDeliveryTypeNames() != null && !item.getDeliveryTypeNames().isEmpty()) {
                product.setDeliveryType(item.getDeliveryTypeNames().get(0));
            }
        }

        // Step 2: 상세 정보 API 호출 (Showroom)
        fetchDetailInfo(product, productNo);

        // Step 3: 첫구매 가격 API 호출 (Best Price)
        fetchBestPriceInfo(product, productNo);

        return product;
    }

    /**
     * 기존 상품 정보 업데이트
     * @param product 기존 상품 엔티티
     * @param productNo 상품 번호
     * @param item 검색 API에서 가져온 상품 기본 정보
     */
    private void updateProductInfo(MealkitProduct product, Long productNo, SearchResponseDto.ProductItem item) {
        // Step 1: 검색 API 데이터 업데이트 (기본 정보)
        if (item != null) {
            product.setName(item.getName());
            product.setSalesPrice(item.getSalesPrice());
            product.setDiscountedPrice(item.getDiscountedPrice());
            product.setDiscountRate(item.getDiscountRate());
            product.setReviewCount(item.getReviewCount());
            product.setImageUrl(item.getListImageUrl());

            // 배송 타입 (배열의 첫 번째 값)
            if (item.getDeliveryTypeNames() != null && !item.getDeliveryTypeNames().isEmpty()) {
                product.setDeliveryType(item.getDeliveryTypeNames().get(0));
            }
        }

        // Step 2: 상세 정보 API 호출 (Showroom)
        fetchDetailInfo(product, productNo);

        // Step 3: 첫구매 가격 API 호출 (Best Price)
        fetchBestPriceInfo(product, productNo);
    }

    /**
     * Showroom API에서 상세 정보 가져오기
     */
    private void fetchDetailInfo(MealkitProduct product, Long productNo) {
        try {
            String url = SHOWROOM_API + productNo;
            ShowroomResponseDto response = restTemplate.getForObject(url, ShowroomResponseDto.class);

            if (response != null && response.getData() != null) {
                ShowroomResponseDto.ShowroomData data = response.getData();

                // 상품명
                if (data.getName() != null) {
                    product.setName(data.getName());
                }

                // 판매자 (첫 번째만 저장)
                if (data.getSellerNames() != null && !data.getSellerNames().isEmpty()) {
                    product.setSellerName(data.getSellerNames().get(0));
                }

                // 포장타입
                if (data.getStorageType() != null) {
                    product.setStorageType(data.getStorageType());
                }

                // 판매단위
                if (data.getSalesUnit() != null) {
                    product.setSalesUnit(data.getSalesUnit());
                }

                // 중량/용량
                if (data.getVolume() != null) {
                    product.setVolume(data.getVolume());
                }

                // 알레르기 정보
                if (data.getAllergy() != null) {
                    product.setAllergyInfo(data.getAllergy());
                }

                // 소비기한
                if (data.getExpirationDate() != null) {
                    product.setExpirationInfo(data.getExpirationDate());
                }

                log.debug("상세 정보 수집 완료: {}", productNo);
            }
        } catch (Exception e) {
            log.error("Showroom API 호출 실패 (상품 {}): {}", productNo, e.getMessage());
        }
    }

    /**
     * Best Price API에서 첫구매 혜택가 가져오기
     */
    private void fetchBestPriceInfo(MealkitProduct product, Long productNo) {
        try {
            String url = BEST_PRICE_API + productNo;
            BestPriceResponseDto response = restTemplate.postForObject(url, null, BestPriceResponseDto.class);

            if (response != null && response.getData() != null) {
                BestPriceResponseDto.BestPriceData data = response.getData();

                // 첫구매 최대 혜택가
                if (data.getBestPrice() != null) {
                    product.setFirstPurchasePrice(data.getBestPrice());
                }

                // 할인율
                if (data.getBestDiscountRate() != null) {
                    product.setFirstPurchaseDiscountRate(data.getBestDiscountRate());
                }

                log.debug("첫구매 가격 정보 수집 완료: {}", productNo);
            }
        } catch (Exception e) {
            log.error("Best Price API 호출 실패 (상품 {}): {}", productNo, e.getMessage());
        }
    }

    /**
     * 특정 상품 Soft Delete
     */
    public void deleteProduct(Long productNo) {
        List<MealkitProduct> products = repository.findByProductNo(productNo);

        if (products.isEmpty()) {
            throw new RuntimeException("상품을 찾을 수 없습니다: " + productNo);
        }

        MealkitProduct product = products.get(0);
        product.softDelete();
        repository.save(product);

        log.info("상품 {} 삭제됨", productNo);
    }

    /**
     * 삭제되지 않은 모든 상품 조회
     */
    @Transactional(readOnly = true)
    public List<MealkitProduct> getAllActiveProducts() {
        return repository.findByDeletedFalse();
    }
}
