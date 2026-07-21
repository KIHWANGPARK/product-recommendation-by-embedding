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

# 이미지 기반 유사 상품 검색

## 1. 목적

사용자가 이미지를 업로드하면, 그 이미지와 임베딩 유사도가 높은 상품 **5개**를 찾아 보여준다.
장바구니 기반 추천과 마찬가지로 별도 서비스로 분리하지 않고, **product 도메인 내부 기능**으로 추가한다.

- 표본: 데모용으로 등록된 30~40개 상품 대상

## 2. 기존(장바구니 기반 추천) 기능과의 관계

이 기능은 완전히 새로 만드는 게 아니라, **기존 임베딩 검색 인프라에 "이미지를 텍스트로 바꾸는 단계"만 앞에 붙이는 구조**다.

| 구성요소 | 장바구니 기반 추천 | 이미지 기반 검색 |
|---|---|---|
| 입력 | 장바구니 상품 ID 리스트 | 업로드된 이미지 파일 |
| 텍스트 변환 | (불필요, 이미 상품이 텍스트/임베딩을 갖고 있음) | **신규**: GPT-4o Vision으로 이미지 → 설명 텍스트 생성 |
| 임베딩 생성 | 상품 등록 시 이미 생성된 `product.embedding` 재사용 | 위에서 생성한 설명 텍스트를 `TextEmbeddingClient`로 임베딩 (기존 재사용) |
| 유사도 검색 | `getRecommendItemByEmbedding` (여러 상품 평균 임베딩 기준, 신규 작성) | `searchByEmbedding` (임베딩 1개 기준, **기존 메서드 그대로 재사용**) |
| 저장 구조 | `product.embedding` 컬럼 | 동일 (`product.embedding` 컬럼, 별도 테이블 없음) |

즉 새로 구현해야 하는 범위는 **"이미지 → Base64 인코딩 → GPT-4o Vision 설명 생성"** 한 단계뿐이며, 그 이후(텍스트 임베딩 변환, 벡터 유사도 검색)는 기존 코드를 그대로 호출한다.

## 3. 전체 흐름

```
[User] 이미지 업로드
   ↓
[product] 이미지를 Base64로 인코딩
   ↓
[product] GPT-4o Vision API 호출 → 이미지에 대한 텍스트 설명 생성 (신규)
   ↓
[product] 생성된 설명 텍스트를 TextEmbeddingClient로 임베딩 (기존 재사용)
   ↓
[product] searchByEmbedding(임베딩, limit=5) 호출 → 유사도 상위 5개 상품 조회 (기존 재사용)
   ↓
[User] 유사 상품 5개(이미지 포함) 응답
```

## 4. API 설계 (초안, 추후 Request/Response 확정 예정)

| Method | URL | 설명 |
|---|---|---|
| POST | `/api/products/search/image` | 이미지 업로드 기반 유사 상품 검색 |

- Request: `multipart/form-data`로 이미지 파일 전송 (`MultipartFile`)
- Response: 유사 상품 5개 목록 (상품ID, 이름, 가격, 썸네일, 유사도 점수 등 — 필드는 장바구니 추천의 `ProductRecommendResponse`와 유사하게 구성 예정)

## 5. 새로 필요한 구성요소

- **이미지 업로드 처리**: `MultipartFile`을 받는 컨트롤러 메서드 (기존 `ProductController`의 이미지 업로드 API 패턴 참고 가능)
- **Base64 인코딩 로직**: 업로드된 이미지를 GPT-4o Vision API에 보낼 수 있는 형태로 변환
- **신규 클라이언트**: 이미지를 받아 텍스트 설명을 반환하는 Vision 캡셔닝 클라이언트 (`TextEmbeddingClient`가 "텍스트→벡터"였다면, 이번엔 "이미지→텍스트"를 담당)

## 6. 고려 사항

- **데모 표본 관리**: 전체 상품이 아니라 정해진 30~40개만 검색 대상으로 할지, 필터 조건이 필요한지 결정 필요
- **Vision API 응답 시간**: 이미지 캡셔닝 자체가 텍스트 임베딩보다 느릴 수 있어, 사용자 대기 시간 고려
- **이미지 형식/용량 제한**: 업로드 가능한 이미지 크기/포맷 제한 필요 여부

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
