# Redis 로컬 Docker 설치 및 실행 가이드

아래 과정은 macOS 기준이며, Docker Desktop이 설치되어 있다는 전제입니다.

## 1) Docker Desktop 설치/실행
1. Docker Desktop 설치
2. Docker Desktop 실행 상태 확인

## 2) Redis 이미지 받기 및 컨테이너 실행
```bash
# Redis 이미지 다운로드
docker pull redis:7

# Redis 컨테이너 실행
docker run --name ssv-redis -p 6379:6379 -d redis:7
```

## 3) 실행 상태 확인
```bash
docker ps | grep redis
```

## 4) Redis 동작 확인 (컨테이너 내부에서)
```bash
docker exec -it ssv-redis redis-cli ping
```
정상이라면 `PONG`이 출력됩니다.

## 5) Redis 컨테이너 중지/재시작
```bash
# 중지
docker stop ssv-redis

# 재시작
docker start ssv-redis
```

## 6) 자주 사용하는 정리 명령
```bash
# 컨테이너 삭제 (데이터도 함께 삭제됨)
docker rm -f ssv-redis

# 이미지 삭제 (필요 시)
docker rmi redis:7
```

## 7) 애플리케이션 설정 확인
`application.yml`에서 아래 항목이 Redis 설정으로 사용됩니다.
```yaml
ssv:
  redis:
    host: ${SSV_REDIS_HOST:localhost}
    port: ${SSV_REDIS_PORT:6379}
    cache-ttl-seconds: ${SSV_REDIS_CACHE_TTL:300}
```

필요 시 `.env` 또는 환경변수로 `SSV_REDIS_HOST`, `SSV_REDIS_PORT` 값을 지정하세요.
