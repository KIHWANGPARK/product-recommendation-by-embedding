package com.biddy.productservice.application.service;

import com.biddy.productservice.application.usecase.ProductImageSearchUsecase;
import com.biddy.productservice.domain.model.Product;
import com.biddy.productservice.infra.embedding.ProductImageCaptionClient;
import com.biddy.productservice.infra.embedding.TextEmbeddingClient;
import com.biddy.productservice.infra.persistence.ProductJpaRepository;
import com.biddy.productservice.presentation.dto.ProductImageSearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class ProductImageSearchService implements ProductImageSearchUsecase {

    private final RestTemplate restTemplate;
    private final ProductImageCaptionClient productImageCaptionClient;
    private final TextEmbeddingClient textEmbeddingClient;
    private final ProductJpaRepository productJpaRepository;

    @Override
    public List<ProductImageSearchResponse> productRecommendByUploadImage(String imageUrl){

        //이미지 를 가져오기
        byte[] images = restTemplate.getForObject(URI.create(imageUrl),byte[].class);

        // 텍스트로 인코딩
        String base64Image = Base64.getEncoder().encodeToString(images);

        String description = productImageCaptionClient.caption(base64Image);
        log.info("이미지 캡션 결과: {}", description);

        List<Double> embeddingResult = textEmbeddingClient.embed(description);

        String embeddingLiteral =
                embeddingResult.stream().map(String::valueOf).collect(Collectors.joining(",","[","]"));

        List<Product> result = productJpaRepository.searchByEmbedding(embeddingLiteral,5);

        List<ProductImageSearchResponse> responses = result.stream()
                .map(ProductImageSearchResponse::from).collect(Collectors.toList());


        return responses;

    }
}
