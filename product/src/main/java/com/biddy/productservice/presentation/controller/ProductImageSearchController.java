package com.biddy.productservice.presentation.controller;


import com.biddy.productservice.application.usecase.ProductImageSearchUsecase;
import com.biddy.productservice.presentation.dto.ProductImageSearchRequest;
import com.biddy.productservice.presentation.dto.ProductImageSearchResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/products")
@Tag(name = "이미지 검색",description = "업로드 된 이미지를 분석하여 연관된 상품을 추천합니다.")
public class ProductImageSearchController {

    //Base64로 인코딩 이후 임베딩

    private final ProductImageSearchUsecase productImageSearchUsecase;

    //컨트롤러는 변환 만, Usecase 호출 하고 실질적인 수행은 서비스 로직이 한다

    @PostMapping("/recommendations/image-based")
    @Operation(summary = "업로드 이미지 기반 상품 추천",description = "업로드 한 이미지와 유사도가 높은 다른 판매자의 상품을 추천합니다")
    public ResponseEntity<List <ProductImageSearchResponse> > create(
            @RequestBody ProductImageSearchRequest request
            ){
        List<ProductImageSearchResponse> result = productImageSearchUsecase.productRecommendByUploadImage(request.imageUrl());
        return ResponseEntity.ok(result);
    }
}
