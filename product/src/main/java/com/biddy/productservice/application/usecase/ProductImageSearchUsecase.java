package com.biddy.productservice.application.usecase;

import com.biddy.productservice.presentation.dto.ProductImageSearchResponse;

import java.util.List;

public interface ProductImageSearchUsecase {

    List<ProductImageSearchResponse> productRecommendByUploadImage(String imageUrl);
}
