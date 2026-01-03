# Implementation Plan: [Feature Name]

**Status**: Draft | In Progress | Completed
**Created**: YYYY-MM-DD
**Last Updated**: YYYY-MM-DD

---

> **CRITICAL INSTRUCTIONS**: After completing each phase:
> 1. Check off completed task checkboxes
> 2. Run all quality gate validation commands
> 3. Verify ALL quality gate items pass
> 4. Update "Last Updated" date above
> 5. Document learnings in Notes section
> 6. Only then proceed to next phase
>
> **DO NOT skip quality gates or proceed with failing checks**

---

## Overview

### Objective
{기능의 목적과 해결하려는 문제}

### Success Criteria
- [ ] {성공 기준 1}
- [ ] {성공 기준 2}
- [ ] {성공 기준 3}

### Out of Scope
- {이 계획에서 다루지 않는 범위}

---

## Architecture Decisions

### Layer 구조 (Spring-Kotlin-Template 표준)

```
apps/spring-kotlin-template-api/src/main/kotlin/me/geon/
├── interfaces/api/{domain}/
│   ├── {Domain}V1Controller.kt      # REST Controller
│   ├── {Domain}V1ApiSpec.kt         # Swagger 인터페이스
│   └── {Domain}V1Dto.kt             # Request/Response DTO
├── application/{domain}/
│   ├── {Domain}Facade.kt            # Use Case 조합
│   └── {Domain}Info.kt              # Facade 반환 DTO
├── domain/{domain}/
│   ├── {Domain}Model.kt             # Entity (BaseEntity 상속)
│   ├── {Domain}Repository.kt        # Repository 인터페이스
│   └── {Domain}Service.kt           # 비즈니스 로직
├── infrastructure/{domain}/
│   ├── {Domain}JpaRepository.kt     # Spring Data JPA
│   └── {Domain}RepositoryImpl.kt    # Repository 구현체
└── support/error/
    └── ErrorType.kt                 # 에러 타입 확장 (필요시)
```

### 주요 결정사항

| 결정 | 선택 | 근거 |
|------|------|------|
| {결정 1} | {선택한 옵션} | {근거} |

### 모듈 의존성
- [ ] `modules/jpa` - JPA, QueryDSL
- [ ] `modules/redis` - Redis 캐싱 (필요시)
- [ ] `modules/kafka` - 이벤트 발행 (필요시)

---

## Phase 1: Domain Layer (Foundation)

**Goal**: Entity, Repository Interface, Service 구현
**Status**: Pending | In Progress | Completed

### Test Strategy
- Test Type: Unit Test
- Coverage Target: 80%
- Test Location: `src/test/kotlin/me/geon/domain/{domain}/`

### Tasks

**RED (Write Failing Tests First)**
- [ ] `{Domain}ModelTest.kt` 작성
  - Entity 생성 테스트
  - `guard()` 유효성 검증 테스트
  - soft delete (`delete()`, `restore()`) 테스트
- [ ] `{Domain}ServiceTest.kt` 작성 (MockK 사용)
  - 비즈니스 로직 테스트
  - 예외 케이스 테스트 (`CoreException`)
- [ ] 테스트 실행 → 실패 확인

**GREEN (Implement Minimal Code)**
- [ ] `{Domain}Model.kt` 구현
  ```kotlin
  @Entity
  class {Domain}Model(
      // fields
  ) : BaseEntity() {
      override fun guard() {
          require(/* validation */) { "error message" }
      }
  }
  ```
- [ ] `{Domain}Repository.kt` 인터페이스 정의
- [ ] `{Domain}Service.kt` 구현 (`@Transactional`)
- [ ] 테스트 실행 → 통과 확인

**REFACTOR**
- [ ] 코드 정리 및 가독성 개선
- [ ] 불필요한 코드 제거

### Quality Gate

```bash
# 테스트 실행
./gradlew :apps:spring-kotlin-template-api:test --tests "*{Domain}*"

# 코드 스타일 검사
./gradlew ktlintCheck
```

- [ ] 테스트 통과
- [ ] ktlint 통과
- [ ] `BaseEntity` 상속 확인
- [ ] `guard()` 메서드 구현 확인
- [ ] `CoreException` 사용 확인

---

## Phase 2: Infrastructure Layer

**Goal**: Repository 구현체, JPA Repository 구현
**Status**: Pending | In Progress | Completed

### Test Strategy
- Test Type: Integration Test (Testcontainers)
- Coverage Target: 70%
- Test Location: `src/test/kotlin/me/geon/domain/{domain}/`

### Tasks

**RED**
- [ ] `{Domain}ServiceIntegrationTest.kt` 작성
  - Testcontainers MySQL 사용
  - Repository 연동 테스트
- [ ] 테스트 실행 → 실패 확인

**GREEN**
- [ ] `{Domain}JpaRepository.kt` 구현
  ```kotlin
  interface {Domain}JpaRepository : JpaRepository<{Domain}Model, Long> {
      // custom queries
  }
  ```
- [ ] `{Domain}RepositoryImpl.kt` 구현
  ```kotlin
  @Repository
  class {Domain}RepositoryImpl(
      private val jpaRepository: {Domain}JpaRepository
  ) : {Domain}Repository {
      // delegation
  }
  ```
- [ ] 테스트 실행 → 통과 확인

**REFACTOR**
- [ ] QueryDSL 쿼리 최적화 (필요시)
- [ ] N+1 쿼리 확인

### Quality Gate

```bash
# Integration 테스트 실행
./gradlew :apps:spring-kotlin-template-api:test --tests "*IntegrationTest*"

# 전체 테스트
./gradlew :apps:spring-kotlin-template-api:test
```

- [ ] Integration 테스트 통과
- [ ] DB 스키마 정상 생성
- [ ] Layer 위반 없음 (domain에서 infrastructure import 금지)

---

## Phase 3: Application Layer

**Goal**: Facade 구현, Use Case 조합
**Status**: Pending | In Progress | Completed

### Test Strategy
- Test Type: Unit Test
- Coverage Target: 80%

### Tasks

**RED**
- [ ] `{Domain}FacadeTest.kt` 작성 (MockK 사용)
- [ ] 테스트 실행 → 실패 확인

**GREEN**
- [ ] `{Domain}Info.kt` 정의 (Facade 반환 타입)
  ```kotlin
  data class {Domain}Info(
      val id: Long,
      // fields
  ) {
      companion object {
          fun from(model: {Domain}Model) = {Domain}Info(...)
      }
  }
  ```
- [ ] `{Domain}Facade.kt` 구현
  ```kotlin
  @Service
  class {Domain}Facade(
      private val {domain}Service: {Domain}Service
  ) {
      fun create(...): {Domain}Info { ... }
      fun find(id: Long): {Domain}Info { ... }
  }
  ```
- [ ] 테스트 실행 → 통과 확인

**REFACTOR**
- [ ] 트랜잭션 범위 최적화
- [ ] `@Transactional(readOnly = true)` 적용 (조회 메서드)

### Quality Gate

```bash
./gradlew :apps:spring-kotlin-template-api:test
./gradlew ktlintCheck
```

- [ ] Facade 테스트 통과
- [ ] 전체 테스트 통과

---

## Phase 4: Interface Layer (API)

**Goal**: REST API 엔드포인트 구현
**Status**: Pending | In Progress | Completed

### Test Strategy
- Test Type: E2E Test
- Coverage Target: 100% (endpoints)
- Test Location: `src/test/kotlin/me/geon/interfaces/api/`

### Tasks

**RED**
- [ ] `{Domain}V1ApiE2ETest.kt` 작성
  - `@SpringBootTest` + `TestRestTemplate` 또는 `MockMvc`
  - 성공/실패 케이스 테스트
- [ ] 테스트 실행 → 실패 확인

**GREEN**
- [ ] `{Domain}V1ApiSpec.kt` 구현
  ```kotlin
  @Tag(name = "{Domain} V1 API", description = "{도메인} API")
  interface {Domain}V1ApiSpec {
      @Operation(summary = "...", description = "...")
      fun get{Domain}(@Schema(...) id: Long): ApiResponse<{Domain}V1Dto.Response>
  }
  ```
- [ ] `{Domain}V1Dto.kt` 구현
  ```kotlin
  class {Domain}V1Dto {
      data class Request(...)
      data class Response(...) {
          companion object {
              fun from(info: {Domain}Info) = Response(...)
          }
      }
  }
  ```
- [ ] `{Domain}V1Controller.kt` 구현
  ```kotlin
  @RestController
  @RequestMapping("/v1/{domains}")
  class {Domain}V1Controller(
      private val {domain}Facade: {Domain}Facade
  ) : {Domain}V1ApiSpec {
      @GetMapping("/{id}")
      override fun get{Domain}(@PathVariable id: Long) =
          ApiResponse.success({Domain}V1Dto.Response.from({domain}Facade.find(id)))
  }
  ```
- [ ] 테스트 실행 → 통과 확인

**REFACTOR**
- [ ] Swagger 문서 보강
- [ ] 입력 검증 추가 (`@Valid`, `@NotBlank` 등)

### Quality Gate

```bash
# E2E 테스트
./gradlew :apps:spring-kotlin-template-api:test --tests "*E2ETest*"

# 전체 빌드
./gradlew build

# 애플리케이션 실행 후 Swagger 확인
./gradlew :apps:spring-kotlin-template-api:bootRun
# http://localhost:8080/swagger-ui.html
```

- [ ] E2E 테스트 통과
- [ ] 전체 빌드 통과
- [ ] Swagger UI에서 API 확인
- [ ] `ApiResponse<T>` 형식 준수

### HTTP 테스트 파일 작성
- [ ] `http/spring-kotlin-template-api/{domain}-v1.http` 작성
  ```http
  ### Get {Domain}
  GET {{host}}/v1/{domains}/1
  ```

---

## Risk Assessment

| Risk | Probability | Impact | Mitigation |
|------|-------------|--------|------------|
| {리스크 1} | Low/Medium/High | Low/Medium/High | {완화 전략} |

---

## Rollback Strategy

### Phase별 롤백

```bash
# Phase N 커밋들 되돌리기
git log --oneline  # 롤백할 커밋 수 확인
git revert HEAD~{N}..HEAD
```

### DB 마이그레이션 롤백 (필요시)
- DDL 변경 사항 수동 되돌리기
- `deletedAt` 필드 제거 등

---

## Final Validation

```bash
# 전체 빌드 및 테스트
./gradlew clean build

# Layer 위반 검사
grep -r "import.*infrastructure" apps/*/src/main/kotlin/**/domain/
grep -r "import.*infrastructure" apps/*/src/main/kotlin/**/interfaces/

# 테스트 커버리지
./gradlew jacocoTestReport
# build/reports/jacoco/test/html/index.html 확인
```

---

## Notes & Learnings

### Phase 1
-

### Phase 2
-

### Phase 3
-

### Phase 4
-

---

## Progress Summary

| Phase | Status | Completion Date |
|-------|--------|-----------------|
| Phase 1: Domain | Pending | |
| Phase 2: Infrastructure | Pending | |
| Phase 3: Application | Pending | |
| Phase 4: Interface | Pending | |

---

## File Checklist

### 필수 생성 파일
- [ ] `domain/{domain}/{Domain}Model.kt`
- [ ] `domain/{domain}/{Domain}Repository.kt`
- [ ] `domain/{domain}/{Domain}Service.kt`
- [ ] `infrastructure/{domain}/{Domain}JpaRepository.kt`
- [ ] `infrastructure/{domain}/{Domain}RepositoryImpl.kt`
- [ ] `application/{domain}/{Domain}Facade.kt`
- [ ] `application/{domain}/{Domain}Info.kt`
- [ ] `interfaces/api/{domain}/{Domain}V1ApiSpec.kt`
- [ ] `interfaces/api/{domain}/{Domain}V1Controller.kt`
- [ ] `interfaces/api/{domain}/{Domain}V1Dto.kt`

### 필수 테스트 파일
- [ ] `domain/{domain}/{Domain}ModelTest.kt`
- [ ] `domain/{domain}/{Domain}ServiceIntegrationTest.kt`
- [ ] `interfaces/api/{Domain}V1ApiE2ETest.kt`

### HTTP 테스트
- [ ] `http/spring-kotlin-template-api/{domain}-v1.http`
