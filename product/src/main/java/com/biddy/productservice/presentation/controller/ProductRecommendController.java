package com.biddy.productservice.presentation.controller;

import com.biddy.productservice.application.usecase.ProductRecommendUsecase;
import com.biddy.productservice.domain.model.Product;
import com.biddy.productservice.presentation.dto.ProductRecommendRequest;
import com.biddy.productservice.presentation.dto.ProductRecommendResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/products")
@Tag(name = "product-recommend-bycart", description = "장바구니에 담긴 상품과 연관성 있는 상품을 추천합니다.")
public class ProductRecommendController {

    // 컨트롤러가 ProductRecommendRequest를 ProductRecommendResponse로 응답

    private final ProductRecommendUsecase productRecommendUsecase;


    @PostMapping("/recommendations/cart-based")
    @Operation(summary = "장바구니 기반 상품 추천", description = "장바구니에 담긴 상품들과 유사도가 높은 다른 판매자의 상품을 추천합니다. 로그인 필요.")
    public ResponseEntity <List <ProductRecommendResponse> > create(
            @RequestHeader("X-Member-Id") Long userId,
            @RequestBody ProductRecommendRequest request){


        //컨트롤러는 변환 만, Usecase 호출 하고 실질적인 수행은 서비스 로직이 한다


        List <ProductRecommendResponse> recommendItems =
                productRecommendUsecase.productRecommendByCart(userId,request.cartProductIds());

        return ResponseEntity.ok(recommendItems);



    }


}
