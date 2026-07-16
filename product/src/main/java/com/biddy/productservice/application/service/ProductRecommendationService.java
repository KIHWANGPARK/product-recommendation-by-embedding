package com.biddy.productservice.application.service;

import com.biddy.productservice.application.usecase.ProductRecommendUsecase;
import com.biddy.productservice.domain.model.Product;
import com.biddy.productservice.infra.persistence.ProductJpaRepository;
import com.biddy.productservice.presentation.dto.ProductRecommendResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.tags.form.SelectTag;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class ProductRecommendationService implements ProductRecommendUsecase {


    private final ProductJpaRepository productJpaRepository;

    @Override
    public List<ProductRecommendResponse> productRecommendByCart(Long userId, List<Long> productIds) {

        // 조회 된 상품들을 참고하여  장바구니에 없는 다른 사용자가 등록 한 상품들 나열
        // 유사도가 높은 상품들을 보여준다
        List<Product> recommendedItemByCart = productJpaRepository.getRecommendItemByEmbedding(productIds);

        // ProductRecommendResponse 로 변환하기
        List<ProductRecommendResponse>  result =
        recommendedItemByCart.stream().map(x -> ProductRecommendResponse.from(x))
                .collect(Collectors.toList());

        return result;


    }
}
