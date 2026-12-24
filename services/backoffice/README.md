# TableLink Backoffice

TableLink의 사업자 신청서와 관리자 승인 흐름을 담당하는 백오피스 서비스입니다.

## 주요 역할

- 사업자 입점 신청서 등록/조회/승인/거절
- 신청서 승인 후 도메인 서비스 연동
- AI 리뷰 기반 신청서 검토 확장
- Kafka 기반 신청 결과 이벤트 발행
- `@Authorize` 기반 선언형 권한 검증

## 기술 스택

- Java 17
- Spring Boot 3.5
- Spring Data JPA
- PostgreSQL
- Kafka
- QueryDSL
- OpenFeign
- OpenAI API

## 실행 전 설정

해당 서비스 디렉터리의 `.env.example`을 참고하여
`.env` 파일을 생성하고 필요한 환경변수를 설정합니다.

## 기본 포트

- 8082

## 빌드 및 실행

프로젝트 루트에서 실행합니다.

```bash
./gradlew :services:backoffice:build
./gradlew :services:backoffice:bootRun
```

## Swagger

http://localhost:8082/swagger-ui/index.html

## Health Check

http://localhost:8082/actuator/health