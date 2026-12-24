# TableLink Discovery Server

Spring Cloud Netflix Eureka 기반의 서비스 디스커버리 서버입니다.

## 주요 역할

- 마이크로서비스 등록 및 탐색
- 서비스 인스턴스 정보 관리
- 서비스 간 통신을 위한 등록 정보 제공

## 기술 스택

- Java
- Spring Boot
- Spring Cloud Netflix Eureka Server

## 기본 포트

- 8761

## 빌드 및 실행

프로젝트 루트에서 실행합니다.

```bash
./gradlew :services:discovery-server:build
./gradlew :services:discovery-server:bootRun
```

## Eureka Dashboard

http://localhost:8761

## Health Check

http://localhost:8761/actuator/health