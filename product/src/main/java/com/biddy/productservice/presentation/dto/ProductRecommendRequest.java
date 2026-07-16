package com.biddy.productservice.presentation.dto;

import java.util.List;

public record ProductRecommendRequest(
        List<Long> cartProductIds
) {
}
