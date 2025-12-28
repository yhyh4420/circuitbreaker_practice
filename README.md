# Circuit Breaker 실습 프로젝트

Resilience4j를 활용한 서킷브레이커 패턴 실습 프로젝트입니다.

## 구조

```
circuit-breaker-demo/
├── docker-compose.yml
├── demo1/                  # 메인 클라이언트 (port 8080)
├── primary-server/         # Primary 서버 (port 8081)
└── fallback-server/        # Fallback 서버 (port 8082)
```

| 서비스 | 포트 | 설명 |
|--------|------|------|
| demo1 | 8080 | Resilience4j 서킷브레이커가 적용된 메인 클라이언트 |
| primary-server | 8081 | Redis 실패율에 따라 성공/실패 응답 |
| fallback-server | 8082 | 항상 200 OK 반환 (폴백용) |
| redis | 6379 | 실패율 저장 |

## 서킷브레이커 설정

| 설정 | 값 |
|------|-----|
| Timeout | 5초 |
| Retry | 3회 (지수 백오프) |
| 실패율 임계치 | 50% |
| 슬라이딩 윈도우 | 10개 요청 |
| OPEN 상태 유지 | 10초 |

## 실행 방법

### Docker Compose로 실행

```bash
# 각 프로젝트 빌드
cd demo1 && ./gradlew bootJar && cd ..
cd primary-server && ./gradlew bootJar && cd ..
cd fallback-server && ./gradlew bootJar && cd ..

# Docker Compose 실행
docker-compose up --build

# 백그라운드 실행
docker-compose up -d --build
```

### 로컬에서 개별 실행

```bash
# 1. Redis 실행
redis-server

# 2. Fallback Server (터미널 1)
cd fallback-server && ./gradlew bootRun

# 3. Primary Server (터미널 2)
cd primary-server && ./gradlew bootRun

# 4. Main Client (터미널 3)
cd demo1 && ./gradlew bootRun
```

## 실습 시나리오

### 1. 정상 상태 확인

서버 시작 후 1초마다 Primary Server를 호출합니다. 로그에서 확인:

```
Circuit State: CLOSED
Failure Rate: 0.0%
```

### 2. 실패율 설정

Redis에 실패율을 설정하여 장애 상황을 시뮬레이션합니다:

```bash
# Docker 환경
docker exec -it circuit-breaker-redis redis-cli SET failure_rate 80

# 로컬 환경
redis-cli SET failure_rate 80
```

### 3. 서킷브레이커 상태 확인

```bash
curl http://localhost:8080/circuit-breaker/status
```

응답 예시:
```json
{
  "state": "OPEN",
  "failureRate": 80.0,
  "numberOfBufferedCalls": 10,
  "numberOfFailedCalls": 8,
  "numberOfSuccessfulCalls": 2
}
```

### 4. 서킷브레이커 동작 흐름

```
CLOSED (정상)
    ↓ 실패율 50% 초과
OPEN (차단) → Fallback Server로 요청
    ↓ 10초 후
HALF_OPEN (테스트)
    ↓ 성공 시 → CLOSED
    ↓ 실패 시 → OPEN
```

### 5. 복구

```bash
# 실패율 0으로 설정
redis-cli SET failure_rate 0
```

10초 후 HALF_OPEN 상태에서 테스트 성공 시 CLOSED로 복구됩니다.

## API 엔드포인트

| 엔드포인트 | 설명 |
|-----------|------|
| `GET /circuit-breaker/status` | 서킷브레이커 상태 조회 |
| `GET /circuit-breaker/call` | 수동으로 Primary Server 호출 |
| `GET /health` (8081, 8082) | 서버 헬스체크 |

## 기술 스택

- Java 17
- Spring Boot 3.5.6
- Resilience4j 2.2.0
- Redis
- Docker & Docker Compose