# TableLink Restaurant

TableLink의 음식점 도메인 입니다.

## 주요 역할

- 음식점 등록 및 조회 API
- 운영일, 휴무일, 좌석 슬롯 관리
- Redis와 Lua Script 기반 예약 가능 좌석 차감
- Kafka 기반 서비스 등록 이벤트 발행
- 점주/관리자 권한 검증 구조

## 기술 스택

- Java 17
- Spring Boot 3.5
- Spring Data JPA
- MySQL
- Redis
- Kafka
- QueryDSL
- OpenFeign
- AWS S3

## 실행 전 설정

해당 서비스 디렉터리의 `.env.example`을 참고하여
`.env` 파일을 생성하고 필요한 환경변수를 설정합니다.
