# TableLink

음식점 예약 플랫폼을 개발하며 동시성 제어, 데이터 정합성,
대규모 트래픽 처리 및 서비스 운영 환경을 설계하고 검증하는
백엔드 프로젝트입니다.

## 1. 프로젝트 소개

기존 팀 프로젝트에서 직접 개발한 Restaurant와 Backoffice를
기반으로 음식점 예약 도메인에 집중하여 확장하는 개인 프로젝트입니다.

### 개발 목표

- 예약 및 결제 프로세스 구현
- 동시 예약 요청에 대한 좌석 데이터 정합성 확보
- Redis 기반 대기열 및 트래픽 제어
- 부하 테스트를 통한 성능 측정 및 개선
- CI/CD 및 컨테이너 기반 배포 환경 구축
- FastAPI 기반 AI Agent 및 RAG 연동

## 2. 프로젝트 아키텍처

Monorepo 기반의 Gradle Multi-Module MSA 구조를 적용했습니다.

빌드 설정과 라이브러리 버전을 중앙에서 관리하며,
각 서비스는 독립적인 Spring Boot 애플리케이션으로 실행됩니다.

| Module | Responsibility | Database | Port |
|---|---|---|---|
| restaurant | 음식점, 운영일, 좌석 슬롯 관리 | MySQL, Redis | 8081 |
| backoffice | 사업자 입점 신청 및 관리자 승인 | PostgreSQL | 8082 |
| discovery-server | 서비스 등록 및 탐색 | - | 8761 |

### 설계 원칙

- 서비스별 독립적인 빌드 및 실행 단위 유지
- 서비스별 데이터베이스 분리
- OpenFeign 기반 동기 통신
- Kafka 기반 이벤트 발행
- Gradle 프로젝트 간 직접 의존성 제한
- Version Catalog 기반 라이브러리 버전 중앙 관리

## 3. 프로젝트 구조

```text
tablelink
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
├── gradle
│   ├── libs.versions.toml
│   └── wrapper
├── infrastructure
│   └── docker
│       ├── compose.infra.yml
│       └── .env.example
└── services
    ├── restaurant
    ├── backoffice
    └── discovery-server
```

## 4. 기술 스택

| Category | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5.5 |
| Build | Gradle 8.14.3, Version Catalog |
| Spring Cloud | 2025.0.0 |
| ORM | Spring Data JPA, QueryDSL |
| Database | MySQL, PostgreSQL |
| In-Memory Storage | Redis, Redisson |
| Messaging | Apache Kafka |
| Service Discovery | Netflix Eureka |
| Communication | OpenFeign |
| Infrastructure | Docker Compose |
| API Documentation | Swagger, SpringDoc OpenAPI |
| Test | JUnit 5 |

## 5. 빌드 및 의존성 관리

| File | Responsibility |
|---|---|
| settings.gradle | 모듈 구성 및 저장소 정책 관리 |
| build.gradle | 공통 빌드 설정 및 의존성 제한 |
| gradle/libs.versions.toml | 라이브러리 및 플러그인 버전 관리 |
| services/*/build.gradle | 서비스별 의존성 선언 |

### 서비스 간 의존성 제한

서비스 간 내부 구현에 대한 직접적인 참조를 방지하기 위해
루트 Gradle에서 ProjectDependency를 검사합니다.

다음과 같은 서비스 간 프로젝트 의존성을 선언할 경우
Gradle 구성 단계에서 빌드가 실패하도록 설정했습니다.

```gradle
// 금지된 의존성 선언 예시
implementation project(':services:restaurant')
```

## 6. 실행 환경 구성

### 환경변수 설정

각 서비스의 .env.example을 참고하여 .env 파일을 생성합니다.

```bash
cp -n services/restaurant/.env.example services/restaurant/.env
cp -n services/backoffice/.env.example services/backoffice/.env
cp -n infrastructure/docker/.env.example infrastructure/docker/.env
```

실제 데이터베이스 계정 및 외부 API 인증정보를 설정합니다.
.env 파일은 Git 추적 대상에서 제외합니다.

### 로컬 개발 환경

| Infrastructure | Port | Environment |
|---|---|---|
| MySQL | 3306 | Local |
| PostgreSQL | 5432 | Local |
| Redis | 6379 | Local |
| Kafka | 9092 | Docker |
| ZooKeeper | 2181 | Docker 내부 |

### Kafka 및 ZooKeeper 실행

```bash
docker compose -f infrastructure/docker/compose.infra.yml up -d
```

### 전체 인프라 Docker 실행

```bash
docker compose -f infrastructure/docker/compose.infra.yml --profile full up -d
```

전체 인프라를 Docker로 실행할 경우 서비스별 .env의
접속 포트 및 인증정보를 Docker 환경에 맞게 변경합니다.

| Infrastructure | Docker Host Port |
|---|---|
| MySQL | 13306 |
| PostgreSQL | 15432 |
| Redis | 16379 |
| Kafka | 9092 |

## 7. 빌드 방법

모든 Gradle 명령어는 프로젝트 루트에서 실행합니다.

### 전체 빌드

```bash
./gradlew clean build
```

### 모듈별 빌드

```bash
./gradlew :services:discovery-server:build
./gradlew :services:restaurant:build
./gradlew :services:backoffice:build
```

### 전체 테스트

```bash
./gradlew test
```

## 8. 애플리케이션 실행

각 애플리케이션은 별도의 터미널에서 순서대로 실행합니다.

### Discovery Server

```bash
./gradlew :services:discovery-server:bootRun
```

### Restaurant

```bash
./gradlew :services:restaurant:bootRun
```

### Backoffice

```bash
./gradlew :services:backoffice:bootRun
```

IntelliJ에서 실행할 경우 각 서비스의 Working Directory를
해당 서비스 디렉터리로 설정합니다.

## 9. 서비스 접속

| Service | URL |
|---|---|
| Eureka Dashboard | http://localhost:8761 |
| Restaurant Swagger | http://localhost:8081/swagger-ui/index.html |
| Backoffice Swagger | http://localhost:8082/swagger-ui/index.html |
| Restaurant Health | http://localhost:8081/actuator/health |
| Backoffice Health | http://localhost:8082/actuator/health |

## 10. 서비스별 문서

- [Restaurant](services/restaurant/README.md)
- [Backoffice](services/backoffice/README.md)
- [Discovery Server](services/discovery-server/README.md)