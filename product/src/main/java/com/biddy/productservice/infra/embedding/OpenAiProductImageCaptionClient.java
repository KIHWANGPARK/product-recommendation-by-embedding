package com.biddy.productservice.infra.embedding;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class OpenAiProductImageCaptionClient implements ProductImageCaptionClient{

    private record CaptionRequest(String model, List<Message> messages){}
    private record Message(String role, List<Content> content){}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record Content(String type, String text, ImageUrl image_url){}
    private record ImageUrl(String url){}


    private record CaptionResponse(List<Choice> choices){}
    private record Choice(ResponseMessage message){}
    private record ResponseMessage(String content){}



    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public OpenAiProductImageCaptionClient(
            RestClient.Builder restClientBuilder,
            @Value("${OPENAI_API_KEY:}") String apiKey,
            @Value("${OPENAI_BASE_URL:https://api.openai.com/v1}") String baseUrl,
            @Value("${OPENAI_VISION_MODEL:gpt-4o}") String model) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public String caption(String base64Image){
        ImageUrl imageUrl = new ImageUrl("data:image/jpeg;base64,"+base64Image);
        Content textContent = new Content("text","이 상품 이미지를 보고, 상품명/종류/특징을 간결하게 한국어로 설명해줘. 다른 상품들 중 이 상품과 가장 유사한 상품을 보여줄 예정이야"
                ,null);
        Content imageContent = new Content("image_url",null,
                imageUrl);
        Message message = new Message("user",List.of(textContent,imageContent));
        CaptionRequest captionRequest = new CaptionRequest(model,List.of(message));



        CaptionResponse response = restClient.post().uri("/chat/completions").header(HttpHeaders.AUTHORIZATION
        ,"Bearer "+apiKey).body(captionRequest).retrieve().body(CaptionResponse.class);

        return response.choices().get(0).message().content();
    }
}
