# B2C 학습 플랫폼 백엔드 팀스카이 API 프로젝트

대규모 트래픽을 다루는 B2C 학습 플랫폼의 '단원별 문제 풀이' 및 '풀이 이력 조회' API 백엔드 레포지토리 수준의 아키텍처 및 성능 최적화(Tuning) 결정 사항들을 요약합니다.

## 1. 아키텍처 및 도메인 모델링
도메인 중심 기동(DDD)의 핵심 철학을 준수하며 관리성을 높이기 위해 **Pragmatic DDD** 관점에서 멀티 모듈과 구조를 채택했습니다.

### 멀티 모듈 아키텍처 (`core-domain`, `core-infrastructure`, `app-api`)
- **`core-domain`**: 순수한 자바/JPA 객체만 위치합니다. 까다로운 객관식/복수정답 처리와 `부분 채점` 비즈니스 로직을 `Problem.score()` 메서드로 내부 캡슐화시켜 무분별한 Setter를 차단했습니다.
- **`core-infrastructure`**: 데이터액세스. 인터페이스 기반 Repository와 Spring Data JPA, QueryDSL 확장 구현체를 두어 계층 독립성을 보장합니다.
- **`app-api`**: 외부 사용자와의 인터페이스(Controller, DTO 기록, GlobalExceptionHandler), Transaction 통제 역할을 담당하여 도메인 비즈니스에 영향이 가지 않도록 합니다.

## 2. 핵심 성능 최적화 및 문제 해결(Performance Tuning) 기법

거대 트래픽과 대규모 Problem 테이블을 고려하여 치명적인 DB 병목을 해소할 다음과 대비책을 적용했습니다.

### A. 미응시 풀이 단건 랜덤 추출: `ORDER BY RAND()` 풀스캔 배제
수백만 건의 데이터가 쌓일 경우 `ORDER BY RAND() LIMIT 1`은 치명적인 자원 소모와 성능 저하, 락 경합을 일어납니다. 이를 우회하고자 2단계 애플리케이션 혼합 Extraction을 도입했습니다.
- **1단계 (DB Layer)**: 사용자가 아직 풀지 않은 문제의 PK(ID 조각)만 커버링 인덱스를 태워 가볍게 선착순 `LIMIT 100`만 스캔합니다(`ProblemQueryRepositoryImpl`).
- **2단계 (App Layer)**: Java 서버 메모리로 올려진 100개의 짧은 `List<Long>` 배열을 `Collections.shuffle()` 처리 후 그 중 랜덤한 1개의 문제 PK만 도출하여, 1차 캐시/영속성 컨텍스트(또는 DB)로부터 `findById(id)` 단건 조회를 실행합니다. DB 부하를 App 단으로 효과적으로 분산시킵니다.

### B. "직전 스킵 문제"의 레디스 없는 무상태(Stateless) 제어
사용자가 '건너뛰기'를 눌렀고 다음 문제에서 이것이 노출되지 않아야 하는 조건을 Redis에 의존하지 않도록, `Random` 조회 API의 `@RequestParam(lastSkippedProblemId)` 파라미터로 클라이언트 측에서 동적으로 넘기게 설정하여 API 무상태 유지와 불필요한 IO 부하 낭비를 걷어냈습니다.

### C. 30명 이상 열람 시 노출되는 '정답률'의 동시성 카운팅 설계
열람 시마다 전체 `AnswerHistory` 테이블에서 30건을 `COUNT()`하고 합계를 내는 것은 오버헤드가 막대합니다. 
- `Problem` 테이블 내에 정답 카운트를 반정규화 배치하고, 정답 제출(`submitAnswer()`) 시점 엔티티의 로컬 변수에 단순히 값을 더해 커밋하는 Lost Update 위험 기반의 객체 수정을 피했습니다.
- 대신 JPA `@Modifying`을 사용한 네이티브 JPQL 레벨에 `UPDATE Problem SET totalSolveCount = totalSolveCount + 1` 등 **Atomic 원자성 연산 쿼리 동작**을 주입하여 높은 동시성 환경에서도 값이 오염될 리스크를 깔끔히 예방했습니다.

## 3. 실행 및 테스트 (Test & Infrastructure)
- **실행**: 프로젝트 루트의 `docker-compose.yml` 리소스를 통해 무거운 MySQL 8.x 컨테이너를 한 줄만의 `docker-compose up -d --build` 명령으로 즉각 구동할 수 있습니다.
- **테스트**: Mocking이나 불필요한 WebEnvironment가 개입되지 않는 순수 도메인 로직 테스팅(`com.teamsky.domain.problem.ProblemTest`) 환경을 구축했습니다. 가장 요구사항이 비약될 수 있는 "오답이 포함되도 정답이면 부분 정답 인정 / 완벽하게 동일하면 정답 / 틀리면 배제" 시나리오를 통과시킵니다.
- **Swagger URL**: `http://localhost:8080/swagger-ui.html`