# InterviewRoom

개발자 면접의 예상 질문과 실제 질문을 기록하고, 답변/복습 상태/학습 자료를 관리하는 웹 애플리케이션입니다. V1~V4 범위로 1차 구현과 데모 배포 검증을 마쳤습니다.

- **구분 / 기간**: 개인 프로젝트 (2026.06 ~ 2026.12)
- **데모**: https://interviewroom-demo.codewithyg.dev/ (한국 IP, 로그인 없이 체험 가능)
- **역할**: 백엔드 설계/구현/테스트 및 홈서버 배포 (프론트엔드 UI 구성에 Google Antigravity 활용)

| 메인 화면 | 질문 목록 | 질문 등록 |
| :---: | :---: | :---: |
| ![메인 화면](docs/images/main.png) | ![질문 목록](docs/images/question_list.png) | ![질문 등록](docs/images/question-create.png) |

## 구현 범위

V1부터 V4까지 단계별로 기능을 붙였고, 1차 버전은 여기서 마무리했습니다.

- **V1 (질문 기록)**: 질문/답변 CRUD, 카테고리/난이도/유형 분류
- **V2 (질문 탐색)**: 질문/답변 검색, 복합 필터, 최신순/오래된순 정렬, 서버 페이징
- **V3 (복습)**: 즐겨찾기, 복습 상태, 마지막 복습 시각 및 관련 필터
- **V4 (자료/운영)**: 학습 자료 관리 및 질문 연결, 대시보드 요약 API, 세션별 쓰기 권한, 데모 배포

V5(회원/인증)와 V6(AI 면접 연습)는 당장 늘리지 않고 V1~V4 범위에서 마감했습니다.

## 기술 스택

**Backend**  
![Java](https://img.shields.io/badge/Java-007396?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/SpringBoot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![QueryDSL](https://img.shields.io/badge/QueryDSL-2563EB?style=for-the-badge&logo=querydsl&logoColor=white)

**Database**  
![MySQL](https://img.shields.io/badge/MySQL-4169E1?style=for-the-badge&logo=mysql&logoColor=white)
![H2](https://img.shields.io/badge/H2-4479A1?style=for-the-badge)

**Frontend**  
![Vite](https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![React](https://img.shields.io/badge/React-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)

**Infrastructure**  
![Docker Compose](https://img.shields.io/badge/Docker_Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Nginx](https://img.shields.io/badge/Nginx-009639?style=for-the-badge&logo=nginx&logoColor=FFFFFF)
![Cloudflare Tunnel](https://img.shields.io/badge/Cloudflare_Tunnel-404041?style=for-the-badge&logo=cloudflare&logoColor=C45400)

## 시스템 구조 및 데모 운영

홈서버 Proxmox의 전용 VM에서 Docker Compose로 Nginx, Spring Boot, MySQL을 띄우고, Cloudflare Tunnel로 외부 HTTPS 요청을 받습니다.

```mermaid
flowchart LR
    User["브라우저"] -->|HTTPS| CF["Cloudflare"]
    subgraph VM["Proxmox 데모 VM"]
        CFD["cloudflared"]
        NGX["Nginx"]
        FE["React 정적 파일"]
        BE["Spring Boot API"]
        DB[("MySQL")]
        JOB["systemd 정리 작업<br/>(매일 04:00 KST)"]
    end

    CF -->|Tunnel| CFD
    CFD --> NGX
    NGX --> FE
    NGX -->|/api/v1| BE
    BE --> DB
    JOB -.->|만료 데이터 삭제| DB
```

공개 데모는 로그인 없이 체험할 수 있도록 아래 기준으로 운영하고 있습니다.

- **접속 범위**: 한국 IP에서만 접근 허용
- **쓰기 보호**: 현재 세션이 등록한 항목만 수정/삭제 가능, 등록 API 요청 제한, HTTPS 쿠키, 다른 출처의 등록 요청 거절
- **데이터 정리**: 매일 04:00 KST에 등록 후 24시간이 지난 체험 질문/자료와 연결만 삭제하고, 기본 샘플 데이터는 유지

## 개발하면서 신경 쓴 부분

### 1. QueryDSL 복합 검색과 동률 정렬

검색어와 여러 필터가 선택적으로 조합되도록, 값이 들어온 조건만 QueryDSL로 동적 조합했습니다. 등록 시각이 같은 질문이 여럿 있을 때 페이지를 넘기며 순서가 바뀌는 문제를 막기 위해 정렬 기준에 `id`를 보조 키로 붙였고, 응답에 현재 페이지/페이지 크기/전체 건수를 함께 내려주도록 했습니다.

동률 정렬, 빈 결과, 마지막 페이지를 초과한 요청을 테스트로 확인했습니다.

### 2. 대시보드 전역 조회 제거

초기 구조에서는 앱을 열 때 대시보드 집계를 위해 질문 전체 목록을 받아왔습니다. 질문 목록이나 학습 자료 목록으로 바로 들어가도 불필요한 조회가 생겼기 때문에, DB 집계 결과와 최근 질문 최대 4건만 내려주는 `GET /api/v1/questions/summary` API로 분리했습니다.

이후 브라우저에서 질문 목록과 학습 자료 목록에 직접 진입했을 때 질문 전체 조회 요청이 나가지 않는 것을 확인했습니다.

### 3. 세션 권한과 학습 자료 삭제 규칙 분리

공개 데모에서는 방문자가 자기 학습 자료를 삭제할 때, 다른 세션의 질문에 연결된 참조까지 같이 사라지는 문제가 있었습니다. 이를 막기 위해 수동 삭제와 자동 정리의 기준을 나눴습니다.

- **수동 삭제**: 본인 세션이 등록한 자료인지 먼저 확인하고, 질문에 연결된 상태라면 삭제를 막아 마지막 연결을 해제한 뒤에만 지워지도록 했습니다.
- **자동 정리**: 매일 04:00 KST에 만료된 체험 자료와 해당 연결을 같은 트랜잭션에서 삭제하고, 질문과 샘플 데이터는 건드리지 않도록 했습니다.

삭제 요청별 응답은 아래처럼 검증했습니다.

- 다른 세션이 등록한 자료 삭제: `403 Forbidden`
- 내 자료가 질문에 연결된 상태에서 삭제: `409 Conflict`
- 연결 해제 후 내 자료 삭제: `204 No Content`

## 테스트 및 확인

- **백엔드 테스트**: 104건 통과 (삭제 정책 변경 시점 실행 기준)
    - 동률 정렬, 빈 결과, 마지막 페이지 초과 요청
    - 자료 삭제 권한 및 연결 상태별 응답(`403` / `409` / `204`)
    - 만료 데이터 정리 시 질문/샘플 보존 여부
- **수동 확인 (배포 당시 기준)**
    - 질문/학습 자료 목록 직접 진입 시 질문 전체 조회 미발생
    - 한국 IP 외부 접속, 세션별 쓰기 권한, 등록 API 요청 제한, HTTPS 쿠키, 타 출처 등록 요청 거절

## 프로젝트 구조 및 실행

```text
interviewroom/
├── backend/     # Spring Boot API (Gradle, Dockerfile, sql/)
├── frontend/    # React + TypeScript + Vite (Dockerfile, nginx.conf)
└── docs/
    └── images/  # README 화면 캡처
```

- 백엔드 테스트: `backend/`에서 `./gradlew test`
- 프론트엔드 개발/빌드: `frontend/`에서 `npm run dev` / `npm run build`

`docker-compose` 설정과 04:00 KST 정리 스크립트는 아직 저장소에 포함하지 않았습니다.

## 회고 및 남은 정리

당장 기능을 더 붙이기보다 V1~V4에서 핵심 흐름과 데모 운영을 검증한 상태로 1차 버전을 닫았습니다. 돌이켜보면 아쉬운 부분과 아직 손볼 부분은 아래와 같습니다.

- **삭제 규칙이 두 곳에 나뉘어 있음**: 수동 삭제는 Spring Boot에서 처리하고, 만료 정리는 `systemd` 작업이 MySQL에 직접 접근해 삭제합니다. 스키마나 연관관계가 바뀔 때 양쪽을 같이 수정해야 하는 구조라 추후 주의가 필요합니다.
- **수치 근거 부족**: `summary` API 분리 전후의 응답 크기/쿼리 수나 QueryDSL 검색 쿼리의 `EXPLAIN` 결과는 아직 따로 측정해 남기지 않았습니다.
- **남은 작업**: 모바일 레이아웃/사이드바/열 정렬/로고/파비콘 등 UI 세부 수정, PR 단위 CI 추가, 저장소에 빠진 배포 설정 템플릿 정리