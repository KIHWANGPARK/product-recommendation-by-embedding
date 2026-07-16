# 상품 연관 추천 (장바구니 기반)

## 1. 목적

사용자가 장바구니에 담은 상품들을 기반으로, 임베딩 유사도가 높은 **연관 상품**을 추천한다.
별도의 recommendation 마이크로서비스로 분리하지 않고, 이미 임베딩 인프라(`ProductEmbeddingRepository`, `ProductSemanticSearchService`)를 보유한 **product 도메인 내부 기능**으로 추가한다.
별도 버튼 클릭 없이, **장바구니 화면에 진입하면 담긴 상품 목록 아래에 자동으로 노출**된다.

## 2. 전체 흐름

```
[User] 장바구니 화면 진입 (버튼 클릭 불필요)
   ↓
[Frontend] 장바구니 목록 조회와 함께(또는 직후) 현재 장바구니 상품 ID 목록을 담아 product 도메인 호출
   ↓
[product] Cart(order)로부터 받은 장바구니 상품 목록 기준으로 임베딩 유사도 상품 조회
   - 해당 User가 등록한 상품 제외
   - 이미 장바구니에 담긴 상품 제외
   ↓
[product] 유사도 및 연관성을 높이는 후처리
   - 여러 장바구니 상품에서 중복 추천된 상품은 점수 합산/최고점 유지 등으로 연관성 가중치 반영
   - 유사도 점수순 정렬 및 상위 N개 필터링
   ↓
[User] 추천 상품 리스트 응답
```

## 3. API 설계

| Method | URL | 설명 |
|---|---|---|
| POST | `/api/products/recommendations/cart-based` | 장바구니 상품 기반 연관 상품 추천 조회 (장바구니 화면 진입 시 자동 호출) |

### Request

```json
POST /api/products/recommendations/cart-based

{
  "userId": 123,
  "cartProductIds": [10, 25, 37]
}
```

- `userId`: 로그인 사용자 식별자 — 본인 등록 상품 제외 기준
- `cartProductIds`: 장바구니에 담긴 상품 ID 목록 (프론트가 전달, 혹은 필요 시 order의 Cart 조회 API를 통해 확보)

### Response

```json
{
  "recommendations": [
    {
      "productId": 88,
      "productName": "아디다스 운동화",
      "price": 59000,
      "thumbnailUrl": "https://...",
      "sellerId": 45,
      "sourceProductId": 10,
      "similarityScore": 0.87
    }
  ]
}
```

- `sourceProductId`: 이 추천의 근거가 된 장바구니 상품 ID
- `similarityScore`: 임베딩 유사도 점수

## 4. 필터링 원칙

검색 단계에서부터 제외 조건을 반영하여, 후처리에서는 정렬/랭킹만 담당한다.

- **본인 등록 상품 제외**: 임베딩 유사도 검색 시 `excludeSellerId=userId` 조건 적용
- **장바구니에 이미 담긴 상품 제외**: 임베딩 유사도 검색 시 `excludeProductIds=cartProductIds` 조건 적용
- 위 두 조건은 기존 `ProductSemanticSearchService`에 파라미터 확장이 필요함

## 5. 고려 사항

- **N번의 유사도 검색**: 장바구니 상품 수만큼 검색을 수행하므로, 상품 개수가 많을 경우 배치/병렬 처리 검토
- **연관성 가중치**: 여러 장바구니 상품에서 공통으로 추천된 상품은 단일 상품 기반 추천보다 연관성이 높다고 볼 수 있어, 점수 합산 등 가중치 로직 검토
- **Cold Start**: 장바구니가 비어있으면 추천 자체가 불가 → 프론트에서 버튼 비활성화로 대응

---

# Getting Started

### Reference Documentation

For further reference, please consider the following sections:

* [Official Gradle documentation](https://docs.gradle.org)
* [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/3.5.15/gradle-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/3.5.15/gradle-plugin/packaging-oci-image.html)

### Additional Links

These additional references should also help you:

* [Gradle Build Scans – insights for your project's build](https://scans.gradle.com#gradle)


* Develop 브랜치 Merge 후 전체 재테스트를 위한 업데이트입니다.

* 전체 도메인 이미지 생성을 위한 강제 트리거

* 마지막 전체 CI/CD 동작 확인을 위한 테스트 업데이트

* 파이프라인 최종 성공 여부 확인용 테스트 커밋
