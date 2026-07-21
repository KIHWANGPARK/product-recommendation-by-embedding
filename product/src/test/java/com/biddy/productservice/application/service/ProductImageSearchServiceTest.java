package com.biddy.productservice.application.service;

import com.biddy.productservice.infra.embedding.ProductImageCaptionClient;
import com.biddy.productservice.infra.embedding.TextEmbeddingClient;
import com.biddy.productservice.infra.persistence.ProductJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductImageSearchServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ProductImageCaptionClient productImageCaptionClient;

    @Mock
    private TextEmbeddingClient textEmbeddingClient;

    @Mock
    private ProductJpaRepository productJpaRepository;

    @InjectMocks
    private ProductImageSearchService productImageSearchService;

    @Test
    void caption이_다운로드한_이미지의_base64로_정확히_호출된다() {
        // given
        String imageUrl = "https://example.com/shoes.jpg";
        byte[] fakeImageBytes = "fake-image-bytes".getBytes();
        String expectedBase64 = Base64.getEncoder().encodeToString(fakeImageBytes);
        String expectedDescription = "파란색 나이키 운동화, 흰색 밑창";

        when(restTemplate.getForObject(imageUrl, byte[].class)).thenReturn(fakeImageBytes);
        when(productImageCaptionClient.caption(expectedBase64)).thenReturn(expectedDescription);
        when(textEmbeddingClient.embed(expectedDescription)).thenReturn(List.of(0.1, 0.2, 0.3));

        // when
        productImageSearchService.productRecommendByUploadImage(imageUrl);

        // then
        verify(productImageCaptionClient).caption(eq(expectedBase64));
        verify(textEmbeddingClient).embed(eq(expectedDescription));
    }
}
