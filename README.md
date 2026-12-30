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

<sub>MySQL: 데모 배포/운영 / H2: 로컬 실행(`h2` 프로파일)/테스트</sub>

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
- **쓰기 보호**: 수정/삭제는 해당 리소스 소유 세션, 질문/자료 연결/해제는 질문 소유 세션 기준 / 등록 API 요청 제한, HTTPS 쿠키, 다른 출처의 등록 요청 거절
- **데이터 정리**: 매일 04:00 KST에 실행하도록 설정해 등록 후 24시간이 지난 체험 질문/자료와 연결만 삭제하고, 기본 샘플 데이터는 유지

## 개발하면서 신경 쓴 부분

### 1. QueryDSL 복합 검색과 동률 정렬

`GET /api/v1/questions/page`에서 질문/답변 텍스트의 대소문자 구분 없는 부분 검색과 카테고리, 난이도, 질문 유형, 즐겨찾기, 복습 상태 필터 중 입력된 조건만 QueryDSL로 동적 조합했습니다. offset/limit 기반 서버 페이징을 적용했고, 등록 시각이 같은 질문이 여럿 있을 때 페이지 간 순서가 흔들리지 않도록 `createdAt`과 `id`를 함께 정렬합니다(최신순 모두 내림차순, 오래된순 모두 오름차순).

동률 정렬, 빈 결과, 마지막 페이지를 초과한 요청을 테스트로 확인했습니다.

대표 검색 쿼리(`category = 'SPRING'`, 키워드 `spring`, 최신순 1페이지)에 대해 MySQL에서 `EXPLAIN FORMAT=TRADITIONAL`을 실행한 결과는 아래와 같습니다.

```sql
SELECT q.*
FROM interview_questions AS q
WHERE (
    LOWER(q.question) LIKE LOWER('%spring%')
    OR LOWER(q.answer) LIKE LOWER('%spring%')
)
AND q.category = 'SPRING'
ORDER BY q.created_at DESC, q.id DESC
LIMIT 10 OFFSET 0;
```

| 항목 | 결과 | 해석 |
| --- | --- | --- |
| `type` / `key` | `ALL` / `NULL` | 인덱스를 사용하지 않고 테이블 전체 스캔 |
| `rows` / `filtered` | `18` / `14.29` | 18행 읽고 약 14.29%가 조건 통과할 것으로 추정 |
| `Extra` | `Using where; Using filesort` | 조건 필터링 후 `created_at DESC, id DESC` 별도 정렬 |

현재 데이터 규모에서는 풀 스캔과 별도 정렬로 인한 부담이 크지 않지만, `LOWER(...) LIKE '%키워드%'` 구조는 데이터가 늘어나도 텍스트 컬럼에 B-Tree 인덱스를 태우기 어렵다는 한계를 확인했습니다.

### 2. 대시보드 전역 조회 제거

초기에는 앱을 열 때 대시보드 집계를 위해 질문 전체 목록(`GET /api/v1/questions`)을 조회했습니다. 질문 목록이나 학습 자료 목록으로 바로 진입해도 불필요한 조회가 발생했기 때문에, DB 집계 결과와 최근 질문 최대 4건만 반환하는 `GET /api/v1/questions/summary` API로 분리했습니다.

로컬 H2, 질문 18건(`COUNT(*)` 확인), 미압축 기준으로 측정한 응답 본문 크기는 아래와 같이 줄었습니다.

| API | 응답 본문 크기 |
| --- | ---: |
| `GET /api/v1/questions` | 4,464 B (4.36 KiB) |
| `GET /api/v1/questions/summary` | 1,151 B (1.12 KiB) |
| 차이 | **3,313 B 감소 (74.2%)** |

이후 브라우저에서 질문 목록과 학습 자료 목록에 직접 진입했을 때 전체 목록 조회 요청이 발생하지 않는 것을 확인했습니다.

### 3. 세션별 쓰기 권한과 학습 자료 삭제 규칙 분리

공개 데모에서는 질문/자료의 수정과 삭제는 해당 리소스의 소유 세션을 검사하고, 질문과 자료의 연결/해제는 질문의 소유 세션을 검사합니다. 이 구조에서는 다른 세션의 질문에 내 자료가 연결될 수 있으므로, 사용자가 자료를 삭제할 때 타 세션의 질문 참조가 함께 사라지지 않도록 수동 삭제와 자동 정리의 기준을 나눴습니다.

- **수동 삭제**: 소유 세션을 먼저 검증한 뒤, 질문에 연결된 상태라면 삭제를 차단하고 마지막 연결이 해제된 경우에만 삭제를 허용합니다.
- **자동 정리**: 매일 04:00 KST에 실행되도록 설정한 정리 스크립트가 만료된 체험 자료와 해당 연결을 같은 MySQL InnoDB 트랜잭션(`FOR UPDATE` 행 잠금 → 연결 삭제 → 자료 삭제 → `COMMIT`)에서 제거합니다. 삭제 기준이 자료 ID와 만료 여부(샘플 제외)이므로, 샘플 질문이나 아직 만료되지 않은 타 세션 질문에 연결된 경우에도 연결만 함께 제거되고 질문 본문과 기본 샘플 데이터는 보존됩니다. 질문 정리는 스크립트 앞부분의 별도 MySQL 호출에서 처리합니다.

삭제 요청별 응답은 아래와 같이 검증했습니다.

- 다른 세션이 등록한 자료 삭제: `403 Forbidden`
- 내 자료가 질문에 연결된 상태에서 삭제: `409 Conflict`
- 연결 해제 후 내 자료 삭제: `204 No Content`

## 테스트 및 확인

- **백엔드 테스트**: 104건 통과 (`QuestionServiceTest.java` 삭제 후 `./gradlew test` 기준)
  - H2 기반 API 통합 테스트: 자료 삭제 권한/연결 상태별 응답(`403` / `409` / `204`), 요약/복습/데모 쓰기 정책
  - H2 기반 JPA 리포지토리 테스트: QueryDSL 동적 검색, 동률 정렬, 빈 결과, 마지막 페이지 초과 요청
  - 컨트롤러 테스트: 서비스 의존성을 모킹한 요청/응답 검증
- **프론트엔드 확인**: 프로덕션 빌드(`npm run build`) 확인
- **정리 스크립트 확인**: SQL 확인 및 `--check` 대상 조회 완료 (조회된 만료 체험 자료는 연결 0건으로, 연결된 만료 자료의 제거 동작은 SQL 기준으로 확인)
- **수동 확인**
  - 질문/학습 자료 목록 직접 진입 시 `GET /api/v1/questions` 전체 조회 미발생 (배포 당시 기준)
  - 한국 IP 외부 접속, 세션별 쓰기 권한, 등록 API 요청 제한, HTTPS 쿠키 확인 (배포 당시 기준)
  - 다른 출처(`Origin: https://example.org`)의 질문 등록 요청 거절(`403 Forbidden`) 확인 (2026-12-30 확인)

## 프로젝트 구조 및 실행

```text
interviewroom/
├── backend/     # Spring Boot API (Gradle, Dockerfile)
├── frontend/    # React + TypeScript + Vite (Dockerfile, nginx.conf)
└── docs/
    └── images/  # README 화면 캡처
```

- **백엔드 실행 (Terminal 1)**: `backend/`에서 `./gradlew bootRun --args='--spring.profiles.active=h2'`
- **프론트엔드 실행 (Terminal 2)**: `frontend/`에서 `npm ci && npm run dev`
- **테스트 및 빌드**
  - 백엔드 테스트: `backend/`에서 `./gradlew test`
  - 프론트엔드 빌드: `frontend/`에서 `npm run build`

`docker-compose` 설정과 04:00 KST 정리 스크립트는 아직 저장소에 포함하지 않았습니다.

## 회고 및 남은 정리

당장 기능을 더 붙이기보다 V1~V4에서 핵심 흐름과 데모 운영을 검증한 상태로 1차 버전을 닫았습니다. 돌이켜보면 아쉬운 부분과 아직 손볼 부분은 아래와 같습니다.

- **삭제 규칙이 나뉘어 있음**: 수동 삭제는 Spring Boot에서 처리하고, 만료 정리는 `systemd` 작업이 MySQL에 직접 접근해 삭제합니다(질문 정리와 자료/연결 정리도 별도 MySQL 호출로 분리). 스키마나 연관관계가 바뀔 때 양쪽을 함께 수정해야 하는 구조라 추후 주의가 필요합니다.
- **대량 검색 시 인덱스 한계**: `EXPLAIN` 확인 결과 소규모 데이터에서는 문제가 없지만, `LOWER(...) LIKE '%키워드%'` 조건 때문에 데이터가 커지면 풀 스캔과 `filesort` 비용이 늘어납니다. 규모가 커질 경우 `(category, created_at, id)` 복합 인덱스 검토나 `FULLTEXT` 인덱스(ngram 등) 전환이 필요합니다.
- **남은 작업**: 정리 작업의 MySQL 소켓 접속 오류 점검, 모바일 레이아웃/사이드바/열 정렬/로고/파비콘 등 UI 세부 수정, PR 단위 CI 추가, 저장소에 빠진 배포 설정 템플릿 정리