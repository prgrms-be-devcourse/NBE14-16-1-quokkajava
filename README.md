<div align="center">

# ☕ 쿼카 카페

**회원가입 없이 이메일 하나로 원두를 주문하는 작은 카페의 온라인 주문 서비스**

매일 오후 2시를 기준으로 배송을 묶고, 같은 날 같은 주소로 들어온 주문은 하나로 합쳐 보냅니다.

[🌐 라이브 데모](https://cafe.haroobuzii.com) · [🛠 관리자 화면](https://cafe.haroobuzii.com/admin) · [📘 API 문서 (Swagger)](https://cafe.haroobuzii.com/swagger-ui/index.html)

<sub>라이브 데모는 발표 기간(~2026-12-04)에만 열려 있습니다.</sub>

![Java](https://img.shields.io/badge/Java-25-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![Next.js](https://img.shields.io/badge/Next.js-16-000000?logo=nextdotjs&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-4-06B6D4?logo=tailwindcss&logoColor=white)

</div>

---

## 📌 목차

1. [프로젝트 소개](#-프로젝트-소개)
2. [핵심 기능](#-핵심-기능)
3. [핵심 비즈니스 규칙](#-핵심-비즈니스-규칙)
4. [기술 스택](#-기술-스택)
5. [시스템 구성](#-시스템-구성)
6. [ERD](#-erd)
7. [API 요약](#-api-요약)
8. [프로젝트 구조](#-프로젝트-구조)
9. [테스트](#-테스트)
10. [로컬에서 실행하기](#-로컬에서-실행하기)
11. [팀 소개와 역할](#-팀-소개와-역할)
12. [협업 방식](#-협업-방식)

---

## 🫘 프로젝트 소개

쿼카 카페는 원두를 파는 작은 카페입니다. 손님은 **회원가입 없이 이메일과 주소만으로** 원두를 주문하고, 카페는 **하루 한 번 오후 2시를 기준으로** 주문을 모아 배송합니다.

이 프로젝트는 이 운영 방식을 그대로 웹 서비스로 옮겼습니다.

- **고객**은 상품을 둘러보고 장바구니에 담아 주문한 뒤, 이메일로 내 주문을 조회합니다.
- **관리자**는 상품을 등록·수정하고, 들어온 주문을 배송일·상태별로 모아 보며 처리합니다.

---

## ✨ 핵심 기능

### 👤 고객

| 기능 | 설명 |
|---|---|
| 상품 목록 · 상세 | 판매 중인 원두를 페이지 단위로 보고, 원산지·설명·가격을 확인합니다 |
| 장바구니 | 브라우저에 저장되어 새로고침해도 유지됩니다 |
| 주문서 · 결제 | 이메일·주소·우편번호를 입력하면 한 번에 주문합니다. 결제 전에 2시 배송 규칙과 주문 합치기를 안내합니다 |
| 주문 완료 | 주문 결과와 배송 예정일을 보여 주고, 기존 주문에 합쳐졌는지도 알려 줍니다 |
| 내 주문 조회 | 이메일로 지금까지의 주문과 상세 내역·진행 상태를 확인합니다 |

### 🛠 관리자

| 기능 | 설명 |
|---|---|
| 상품 관리 | 상품 등록·수정·삭제, 이미지 업로드, 판매 중/중지 전환 |
| 주문 관리 | 상태·배송일로 걸러 보고, 페이지 크기를 바꿔 가며 주문을 확인합니다 |
| 주문 상태 변경 | 정해진 순서대로만 바꿀 수 있습니다 (아래 [주문 상태](#3-주문-상태는-정해진-순서로만-바뀝니다) 참고) |
| 주문 상세 모달 | 목록에서 바로 주문 내용과 상품을 확인합니다 |
| 실시간 주문 알림 | 새 주문이 들어오면 관리자 화면에 바로 팝업으로 알립니다 (SSE) |
| 모바일 대응 | 휴대폰에서도 주문 목록을 볼 수 있습니다 |

---

## 📐 핵심 비즈니스 규칙

### 1. 오후 2시 배송 규칙

주문한 시각(한국 시간)으로 **배송일**을 정합니다.

| 주문 시각 | 배송일 |
|---|---|
| 13:59:59까지 | 당일 |
| 14:00:00부터 | 다음 날 |

- 이 계산은 `DeliveryPolicy` 한 곳에서만 합니다. 프론트는 날짜를 계산하지 않고 서버가 정한 값을 보여 줍니다.
- `Clock`을 주입받아서, 테스트에서 "13:59:59", "14:00:00" 같은 경계 시각을 고정해 검증합니다. 서버가 UTC로 돌아가도 한국 시간 기준으로 판단합니다.

### 2. 같은 날 주문은 하나로 합칩니다

새 주문이 들어오면 아래가 **모두 같은** 기존 주문을 찾습니다.

```text
이메일 · 배송일 · 우편번호 · 주소가 같고
상태가 ORDERED(주문 접수)인 주문
```

```mermaid
flowchart TD
    A[주문 요청] --> B[주문 시각으로 배송일 계산]
    B --> C{합칠 수 있는 주문이 있나?}
    C -- 있음 --> D[기존 주문에 상품 추가<br/>같은 상품이면 수량을 더함]
    D --> E[200 · merged: true<br/>기존 주문에 상품을 추가했습니다]
    C -- 없음 --> F[새 주문 생성]
    F --> G[201 · merged: false<br/>주문이 생성되었습니다]
```

- 이미 준비 중·배송 중·취소된 주문에는 합치지 않습니다.
- 한 상품은 합친 뒤에도 **999개**까지만 담을 수 있습니다.
- 상품 가격은 **주문 시점의 가격**(`unit_price`)으로 저장해서, 나중에 상품 가격이 바뀌어도 주문 금액은 그대로입니다.

### 3. 주문 상태는 정해진 순서로만 바뀝니다

```mermaid
stateDiagram-v2
    direction LR
    [*] --> ORDERED: 주문 생성
    ORDERED --> PREPARING: 준비 시작
    ORDERED --> CANCELED: 취소
    PREPARING --> SHIPPING: 발송
    PREPARING --> CANCELED: 취소
    SHIPPING --> DELIVERED: 배송 완료
    DELIVERED --> [*]
    CANCELED --> [*]
```

허용되지 않은 변경(예: 배송 완료 → 주문 접수)은 `409 Conflict`로 거절합니다.

### 4. 주문된 적 있는 상품은 지우지 않습니다

- 주문 이력이 **없는** 상품은 실제로 삭제합니다.
- 주문 이력이 **있는** 상품은 지우지 않고 **판매 중지**로 바꿔서, 지난 주문 내역이 깨지지 않게 합니다.

---

## 🧰 기술 스택

| 구분 | 기술 |
|---|---|
| **Backend** | Java 25, Spring Boot 4.2, Spring Data JPA, Bean Validation, Lombok |
| **Frontend** | Next.js 16 (App Router, Server Components), React 19, React Compiler, TypeScript, Tailwind CSS 4 |
| **Database** | MySQL 8.4 (운영), H2 (개발·테스트) |
| **API 문서** | springdoc-openapi (Swagger UI) |
| **Test** | JUnit 5, Spring MockMvc |
| **Infra** | Docker Compose, Caddy (HTTPS), Oracle Cloud (ARM) |
| **협업** | GitHub Issues · Pull Requests, Notion |

---

## 🏗 시스템 구성

```mermaid
flowchart LR
    U[🧑 브라우저] -->|HTTPS| C[Caddy<br/>cafe.haroobuzii.com]
    C -->|/api · /images · /uploads · /swagger-ui| B[Spring Boot<br/>:8080]
    C -->|그 외 화면| F[Next.js<br/>:3000]
    F -. 서버 렌더링 중 API 호출 .-> C
    B --> D[(MySQL 8.4)]
    B --> V[(상품 이미지<br/>볼륨)]
```

- 화면과 API를 **같은 주소**에서 서비스해서 브라우저의 CORS 제약이 생기지 않습니다.
- 배포 방법은 [`deploy/README.md`](deploy/README.md)를 참고하세요.

---

## 🗂 ERD

```mermaid
erDiagram
    PRODUCT ||--o{ ORDER_ITEMS : "주문됨"
    ORDERS ||--|{ ORDER_ITEMS : "포함"

    PRODUCT {
        BIGINT id PK "상품 id, 자동 증가"
        VARCHAR name "상품명"
        VARCHAR origin "원산지 (선택)"
        VARCHAR description "상품 설명 (선택)"
        VARCHAR image_url "상품 사진 경로 (선택)"
        INT price "가격 (원)"
        BOOLEAN on_sale "판매 중 여부 (기본 true)"
        DATETIME create_date "생성일"
        DATETIME modify_date "수정일"
    }
    ORDERS {
        BIGINT id PK "주문 id, 자동 증가"
        VARCHAR email "고객 구분 (회원가입 없음)"
        VARCHAR address "주소"
        VARCHAR zipcode "우편번호"
        VARCHAR status "ORDERED, PREPARING, SHIPPING, DELIVERED, CANCELED"
        DATE delivery_date "배송 그룹 날짜 (14시 기준)"
        INT total_price "총액"
        DATETIME create_date "생성일"
        DATETIME modify_date "수정일"
    }
    ORDER_ITEMS {
        BIGINT id PK "주문 상품 id"
        BIGINT order_id FK "주문 id"
        BIGINT product_id FK "상품 id"
        INT quantity "수량 (1~999)"
        INT unit_price "주문 당시 가격"
        DATETIME create_date "생성일"
        DATETIME modify_date "수정일"
    }
```

- 회원 테이블 없이 **이메일**로 고객을 구분합니다.
- 한 주문 안에 같은 상품은 한 줄만 있습니다(`order_id + product_id` 유니크). 같은 상품을 또 주문하면 수량을 더합니다.

---

## 🔌 API 요약

| 구분 | 메서드 | URL | 설명 |
|---|---|---|---|
| 상품 | GET | `/api/products` | 판매 중인 상품 목록 (페이징) |
| | GET | `/api/products/{id}` | 상품 상세 |
| 주문 | POST | `/api/orders` | 주문 생성 (합치기 포함, 201 / 200) |
| | GET | `/api/orders?email=` | 내 주문 목록 |
| | GET | `/api/orders/{id}` | 주문 상세 |
| 관리자 상품 | GET | `/api/admin/products` | 전체 상품 목록 (판매 중지 포함, 페이징) |
| | GET | `/api/admin/products/{id}` | 상품 상세 |
| | POST | `/api/admin/products` | 상품 등록 |
| | PUT | `/api/admin/products/{id}` | 상품 수정 |
| | PATCH | `/api/admin/products/{id}` | 판매 중/중지 전환 |
| | DELETE | `/api/admin/products/{id}` | 상품 삭제 (주문 이력이 있으면 판매 중지) |
| | POST | `/api/admin/products/images` | 상품 이미지 업로드 (png·jpg·gif·webp, 5MB 이하) |
| | DELETE | `/api/admin/products/images/{name}` | 업로드한 이미지 삭제 |
| 관리자 주문 | GET | `/api/admin/orders?status=&deliveryDate=&page=&size=` | 주문 목록 (필터·페이징) |
| | GET | `/api/admin/orders/{id}` | 주문 상세 |
| | PATCH | `/api/admin/orders/{id}` | 주문 상태 변경 |
| 알림 | GET | `/api/admin/notifications/stream` | 새 주문 실시간 알림 (SSE) |

<details>
<summary><b>공통 응답 · 에러 형식</b></summary>

조회(GET)가 아닌 요청은 `RsData`로 감싸서 응답합니다.

```json
{ "statusCode": 201, "message": "주문이 생성되었습니다.", "data": { "orderId": 12, "merged": false } }
```

에러도 같은 모양이고, 입력 검증에 실패하면 `data`에 어떤 칸이 왜 틀렸는지 담습니다.

```json
{
  "statusCode": 400,
  "code": "3",
  "message": "잘못된 입력값입니다.",
  "data": [{ "field": "email", "reason": "이메일 형식이 올바르지 않습니다." }]
}
```

| 범위 | 예시 |
|---|---|
| `1` ~ `7` 공통 | 서버 오류, 입력 검증 실패, 파일 크기 초과 등 |
| `101` ~ `105` 주문 | 없는 주문, 허용되지 않은 상태 변경, 판매 중지 상품 주문, 999개 초과 |
| `201` ~ `206` 상품 | 없는 상품, 허용되지 않은 이미지 형식, 5MB 초과, 사용 중인 이미지 삭제 |

전체 명세는 [API 명세서 이슈 #21](https://github.com/quokkajava/cafeproject1/issues/21)과 [Swagger](https://cafe.haroobuzii.com/swagger-ui/index.html)를 참고하세요.

</details>

---

## 📁 프로젝트 구조

```text
cafeproject1/
├── back/cafeproject/                 # Spring Boot
│   └── src/main/java/com/cafeproject/
│       ├── domain/
│       │   ├── product/              # 상품: controller · service · entity · 이미지 저장
│       │   ├── order/                # 주문: 합치기 · 상태 변경 · DeliveryPolicy(14시 규칙)
│       │   └── notification/         # 관리자 실시간 주문 알림 (SSE)
│       └── global/                   # 공통 응답(RsData), 예외 처리, Swagger, 초기 데이터
├── front/cafeproject1/               # Next.js
│   └── src/
│       ├── app/                      # 화면 (고객: / · /cart · /order · /orders, 관리자: /admin)
│       ├── components/               # product · order · admin 컴포넌트
│       └── lib/                      # API 클라이언트, 장바구니
└── deploy/                           # Docker Compose 배포 설정
```

---

## 🧪 테스트

백엔드에 **91개**의 테스트가 있습니다.

| 테스트 | 검증하는 것 |
|---|---|
| `DeliveryPolicyTest` | 14시 전·후 경계, 서버가 UTC여도 한국 시간 기준 |
| `OrderCreateControllerTest` | 새 주문 / 합치기, 주소가 다르거나 준비 중이면 합치지 않음, 999개 상한, 판매 중지 상품 |
| `OrderControllerTest` · `AdminOrderControllerTest` | 주문 조회, 필터·페이징, 상태 변경 규칙 |
| `ProductControllerTest` · `AdminProductControllerTest` | 상품 CRUD, 주문 이력이 있는 상품 삭제 |
| `AdminProductImageControllerTest` · `ImageUrlValidatorTest` | 이미지 형식·크기 검사, 허용된 이미지 주소 |
| `OrderCreatedEventTest` · `AdminOrderNotificationListenerTest` | 주문 생성 후 관리자 알림 |

```bash
cd back/cafeproject
./gradlew test
```

---

## 🚀 로컬에서 실행하기

**필요한 것**: JDK 25, Node.js 24, pnpm (`corepack enable`)

```bash
# 1. 백엔드 (http://localhost:8080, H2 파일 DB · 상품 4개 자동 등록)
cd back/cafeproject
./gradlew bootRun

# 2. 프론트 (http://localhost:3000)
cd front/cafeproject1
pnpm install
pnpm dev
```

<details>
<summary>MySQL로 실행하기</summary>

```bash
cd back/cafeproject
docker compose up -d                          # 로컬 MySQL 8.4
SPRING_PROFILES_ACTIVE=mysql ./gradlew bootRun
```

</details>

| 주소 | 내용 |
|---|---|
| http://localhost:3000 | 고객 화면 |
| http://localhost:3000/admin | 관리자 화면 |
| http://localhost:8080/swagger-ui/index.html | API 문서 |
| http://localhost:8080/h2-console | H2 콘솔 (`jdbc:h2:./db_dev`, `sa`) |

---

## 👥 팀 소개와 역할

| 팀원 | 담당 | API | 화면 | 공통 세팅 |
|---|---|---|---|---|
| **위대연** | 상품 | 관리자 상품 CRUD, 고객 상품 목록 | 관리자 상품 관리, 고객 상품 목록 | 백엔드 골격, `GlobalExceptionHandler` · `ErrorCode`, Swagger |
| **김민재** | 주문 생성 | `POST /api/orders` (14시 규칙, 합치기) | 장바구니, 주문서·결제 | `Order` · `OrderItem` · `OrderStatus` 엔티티, `OrderRepository`, `OrderResponse` |
| **강민지** | 고객 주문 | 내 주문 조회, 주문 상세 | 내 주문 조회, 주문 상세 | 프론트 골격 (라우터, API 클라이언트, 레이아웃) |
| **신종인** | 관리자 주문 | 관리자 주문 목록·상세·상태 변경 | 관리자 주문 관리 | 저장소 세팅 (브랜치 보호, 이슈·PR 템플릿) |

---

## 🤝 협업 방식

- **이슈로 시작해서 PR로 끝냅니다.** 설계(ERD #20, API 명세 #21)부터 기능 하나하나까지 이슈 160여 개로 나누고, 55개의 PR로 합쳤습니다.
- **`main` 브랜치 보호**: 직접 push·강제 push·삭제를 막고, PR을 거쳐야만 merge할 수 있습니다.
- **이슈·PR 템플릿**으로 "무엇을 했고, 어떻게 확인했는지"를 같은 형식으로 남깁니다.
- **결정은 이슈 댓글로 남깁니다.** 예: 주문 합치기 기준(#31), 주문 상태 변경 규칙(#21).
