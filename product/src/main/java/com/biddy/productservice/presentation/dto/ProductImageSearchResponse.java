package com.biddy.productservice.presentation.dto;

import com.biddy.productservice.domain.model.Product;

import java.math.BigDecimal;

public record ProductImageSearchResponse(
        Long productId,
        String name,
        BigDecimal price,
        String imageUrl
) {

    public static ProductImageSearchResponse from(Product product) {
        return new ProductImageSearchResponse(
                product.getId(), product.getName(), product.getPrice(),
                product.getImageUrls().isEmpty() ? null : product.getImageUrls().get(0)
        );
    }
}
