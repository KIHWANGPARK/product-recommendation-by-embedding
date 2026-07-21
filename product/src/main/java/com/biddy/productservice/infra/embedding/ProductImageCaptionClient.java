package com.biddy.productservice.infra.embedding;

public interface ProductImageCaptionClient {

    String caption(String base64Image);
}
