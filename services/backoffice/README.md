# 리얼 맛집 Real Matjip

예약, 대기열, 결제, 테스트, 배포, 트래픽 테스트, AI/RAG 연동까지 확장하는 맛집 예약 플랫폼 백엔드 프로젝트

## 프로젝트 구성

- `restaurant-service`: 음식점, 운영일, 좌석 슬롯, 예약 가능 좌석 차감 도메인
- `backoffice-service`: 사업자 신청서, 관리자 승인, AI 리뷰, 권한 검증 도메인

## 목표

기존 팀 프로젝트에서 직접 담당한 Restaurant Service와 Backoffice Service를 개인 포트폴리오용 프로젝트로 분리해 발전시키는 저장소입니다. 기존 팀 프로젝트의 Git 히스토리는 가져오지 않고, 개인 프로젝트로 확장 가능한 구조만 새로 구성했습니다.

## 기술 스택

- Java 17
- Spring Boot 3.5
- Spring Data JPA
- MySQL, PostgreSQL
- Redis
- Kafka
- QueryDSL
- OpenFeign
- Docker Compose

## 현재 정리 범위

- 프로젝트명 변경: Real Matjip
- 패키지명 변경: `com.realmatjip.restaurant`, `com.realmatjip.backoffice`
- Spring application name 변경
- 민감정보 환경변수화
- 서비스별 README 추가

## 실행 준비

`.env.example`을 참고해 환경변수를 설정한 뒤 각 서비스 디렉터리에서 Gradle 빌드를 실행합니다.

```bash
cd restaurant-service
./gradlew build
```

```bash
cd backoffice-service
./gradlew build
```
