# 1단계: 빌더(Builder) 컨테이너 (Java 21 및 Gradle 8 환경)
FROM gradle:8-jdk21 AS builder
WORKDIR /workspace

# 프로젝트 소스 전체 복사
COPY . .

# app-api 모듈만 선택적으로 bootJar 빌드 (빠른 빌드를 위해 테스트 생략)
RUN gradle :app-api:bootJar -x test

# 2단계: 실행(Runtime) 컨테이너 (가벼운 Alpine JRE 환경으로 이미지 용량 최소화)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# 타임존 설정(한국 시간 적용)
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Seoul /etc/localtime && \
    echo "Asia/Seoul" > /etc/timezone

# 빌더 스테이지에서 생성된 Fat JAR 파일(실행 파일) 복사
COPY --from=builder /workspace/app-api/build/libs/*SNAPSHOT.jar app.jar

# 외부 노출 포트
EXPOSE 8080

# Spring Boot 실행 명령어
ENTRYPOINT ["java", "-jar", "app.jar"]
