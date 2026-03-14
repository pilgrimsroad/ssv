# SSV (Subscription Status Verification)

범용 구독자 검증을 위한 REST API 프로젝트입니다. 외부 시스템이 독자/회원의 구독 상태를 조회하고, 필요 시 인증요청을 등록할 수 있도록 구성했습니다.

## 핵심 목적
- 구독 여부를 빠르게 조회할 수 있는 API 제공
- ID/연락처 기반의 다단계 검증 흐름 지원
- 인증요청 등록(후속 처리용) 기능 제공

## 주요 기능
- **1단계 검증**: ID 기반 구독 상태 조회
- **2단계 검증**: ID + 휴대폰번호 기반 정밀 조회
- **인증요청 등록**: 구독 인증 대기 사용자 정보 등록

## 프로젝트 구조
```
src/main/java/com/david/ssv/
├── SsvApplication.java                  # Spring Boot 메인 애플리케이션
├── config/                              # 설정 클래스
├── controller/                          # REST API 컨트롤러
├── security/                            # Spring Security + JWT
├── init/                                # 초기 데이터 로더
├── entity/                              # JPA 엔티티
├── repository/                          # JPA 기반 데이터 접근
├── service/                             # 비즈니스 로직 서비스
├── dto/                                 # 데이터 전송 객체
├── util/                                # 유틸리티
└── exception/                           # 예외 처리 클래스

src/main/resources/
└── application.yml                      # Spring Boot 설정
```

## 기술 스택
- **Java**: 17
- **Framework**: Spring Boot 3.3.5
- **ORM**: Spring Data JPA (Hibernate, Spring Boot 3.3.5 BOM 관리)
- **Database**: H2 (Spring Boot 3.3.5 BOM 관리)
- **Build Tool**: Gradle 8.12.1
- **API Documentation**: Springdoc OpenAPI 2.6.0 (Swagger UI)
- **Utility**: Lombok (Spring Boot 3.3.5 BOM 관리)

## 실행 방법
```bash
./gradlew clean build
./gradlew bootRun
```

## Redis 실행 (Docker)
```bash
docker run --name ssv-redis -p 6379:6379 -d redis:7
```

## Redis 설치/실행 가이드
- 자세한 절차는 `REDIS_GUIDE.md` 참고

## H2 콘솔 접속
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:ssv;MODE=Oracle;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`
- User: `sa`
- Password: (빈 값)

## API 요약
- `POST /subscription/lookup` : 구독 조회 (#1)
- `POST /subscription/verify` : 구독 인증 (#2)
- `POST /regProfile` : 인증요청 등록 (#3)
- `POST /auth/token` : 사용자 토큰 발급
- `POST /auth/register` : 토큰 발급 사용자 등록
- `GET /auth/users` : 등록된 사용자 조회 (페이지 크기 20 고정)

## 인증 방식 (JWT)
- 모든 API는 `Authorization: Bearer {TOKEN}` 헤더 필요
- 토큰 발급은 DB에 등록된 사용자만 가능
- 기본 사용자 계정 (DataInitializer):
  - id: `user01`
  - pw: `#!!dkfi`

## 응답 포맷
성공 응답은 모두 아래 형태로 반환됩니다.
```json
{
  "success": true,
  "data": { }
}
```

## Redis 캐시/레이트리밋
- 캐시 키: `lookup:{id}:{mobile|none}`
- 캐시 TTL: 5분 (`SSV_REDIS_CACHE_TTL`)
- 레이트리밋: 60 req/min (`SSV_RATE_WINDOW_SECONDS`, `SSV_RATE_MAX_REQUESTS`)
- 레이트리밋 기준: 토큰 subject 우선, 없으면 IP

### Swagger UI에서 JWT 설정
1. `/auth/token`으로 토큰 발급
2. Swagger UI 우측 상단 `Authorize` 클릭
3. `Bearer {TOKEN}` 형식으로 입력 후 인증

### 토큰 발급 예시
```bash
curl -X POST http://localhost:8080/auth/token \
  -H "Content-Type: application/json" \
  -d '{"id":"user01","password":"#!!dkfi"}'
```

### 사용자 등록 예시
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"id":"user02","password":"#!!dkfi"}'
```

### 사용자 목록 조회 예시
```bash
curl -X GET http://localhost:8080/auth/users \
  -H "Authorization: Bearer {TOKEN}"
```

### 사용자 목록 조회 (페이징)
```bash
curl -X GET "http://localhost:8080/auth/users?page=0" \
  -H "Authorization: Bearer {TOKEN}"
```

### 구독 조회 예시 (#1)
```bash
curl -X POST http://localhost:8080/subscription/lookup \
  -H "Authorization: Bearer {TOKEN}" \
  -H "Content-Type: application/json" \
  -d '{ "id": "member001", "mobile": "01012345678" }'
```

### 구독 조회 규칙
1. ID로 1차 조회
2. 결과 0건이면 404 반환
3. 결과 2건 이상이면 ID+휴대폰으로 재조회
4. 재조회 결과 1건이면 구독정보 반환
5. 재조회 결과 2건 이상이면 409 + 구독정보 배열 반환

### lookup vs verify 차이
- `lookup`: 구독 상세 정보(구독정보/결제정보 포함) 반환
- `verify`: 구독자 여부만 반환 (`subscriptionActive`)

### 구독 인증 예시 (#2)
```bash
curl -X POST http://localhost:8080/subscription/verify \
  -H "Authorization: Bearer {TOKEN}" \
  -H "Content-Type: application/json" \
  -d '{ "id": "member001", "mobile": "01012345678" }'
```

### 인증요청 등록 예시
```bash
curl -X POST http://localhost:8080/regProfile \
  -H "Authorization: Bearer {TOKEN}" \
  -H "Content-Type: application/json" \
  -d '{\n    "id": "member004",\n    "mobile": "01022223333",\n    "subscriptionActive": true,\n    "subscriptionInfo": {\n      "mediaCode": "NEWS",\n      "subscriptionStartDate": "2024-12-01",\n      "subscriptionEndDate": "2025-12-01",\n      "readerType": "GENERAL"\n    },\n    "paymentInfo": {\n      "paymentMethod": "CARD",\n      "firstPaymentMonth": "2024-12"\n    }\n  }'
```

## 설정 가이드 (예시)
```yaml
spring:
  application:
    name: ssv
  datasource:
    driver-class-name: org.h2.Driver
    url: jdbc:h2:mem:ssv;MODE=Oracle;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: update
    open-in-view: false

ssv:
  security:
    jwt:
      secret: ${SSV_JWT_SECRET:local-dev-secret-change-me-32-bytes-min}
      expiration-minutes: ${SSV_JWT_EXPIRES_MINUTES:60}
  redis:
    host: ${SSV_REDIS_HOST:localhost}
    port: ${SSV_REDIS_PORT:6379}
    cache-ttl-seconds: ${SSV_REDIS_CACHE_TTL:300}
  rate-limit:
    window-seconds: ${SSV_RATE_WINDOW_SECONDS:60}
    max-requests: ${SSV_RATE_MAX_REQUESTS:60}
```

## 상태 코드
| 코드 | 상태 | 설명 |
|------|------|------|
| 0 | 미인증 | 구독 정보 없음 |
| 1 | 인증 | 구독 인증 완료 |
| 2 | 인증대기 | 구독 신청 중 |
| 9 | 중복 | 결제정보 중복 (2개 이상) |
| 99 | 오류 | 시스템 오류 |

## 운영 권장사항
- 민감정보는 환경변수 또는 비밀관리 시스템 사용
- 운영 환경에서는 Swagger UI 비활성화 또는 접근 제어 적용
- 로그에 개인정보가 남지 않도록 마스킹 처리
