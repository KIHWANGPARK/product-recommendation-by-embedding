package com.biddy.productservice.application.usecase;

import com.biddy.productservice.presentation.dto.ProductRecommendResponse;

import java.util.List;

public interface ProductRecommendUsecase {

    List<ProductRecommendResponse> productRecommendByCart(Long userId, List<Long> productIds);
}
