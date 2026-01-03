# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

```bash
# Build
./gradlew build

# Run all tests
./gradlew test

# Run specific module tests
./gradlew :apps:spring-kotlin-template-api:test

# Run specific test class
./gradlew :apps:spring-kotlin-template-api:test --tests "*OrderServiceTest*"

# Lint check / format
./gradlew ktlintCheck
./gradlew ktlintFormat

# Run applications
./gradlew :apps:spring-kotlin-template-api:bootRun      # API Server
./gradlew :apps:spring-kotlin-template-streamer:bootRun  # Kafka Consumer

# Setup pre-commit hooks
make init

# Start infrastructure (MySQL, Redis, Kafka)
docker-compose -f ./docker/infra-compose.yml up -d
```

## Architecture

### Multi-Module Structure

```
apps/           → Runnable SpringBootApplication modules
modules/        → Reusable infrastructure configs (jpa, redis, kafka)
supports/       → Utility modules (jackson, logging, monitoring)
```

### 4-Layer Architecture (within app modules)

```
interfaces/api/     → Controller, ApiSpec, DTO
        ↓
application/        → Facade, Info
        ↓
domain/             → Service, Entity, Repository Interface
        ↓
infrastructure/     → JpaRepository, RepositoryImpl
```

**Layer dependency rules:**
- `domain/` must NOT import from `infrastructure/`
- `interfaces/` must NOT import from `infrastructure/`
- `application/` must NOT import from `interfaces/`

### Base Package

All code uses base package: `me.geon`

## Key Conventions

### Naming

| Type | Pattern | Example |
|------|---------|---------|
| Entity | `{Domain}Model.kt` | `OrderModel.kt` |
| Repository Interface | `{Domain}Repository.kt` | `OrderRepository.kt` |
| Repository Impl | `{Domain}RepositoryImpl.kt` | `OrderRepositoryImpl.kt` |
| JPA Repository | `{Domain}JpaRepository.kt` | `OrderJpaRepository.kt` |
| Service | `{Domain}Service.kt` | `OrderService.kt` |
| Facade | `{Domain}Facade.kt` | `OrderFacade.kt` |
| Facade Info | `{Domain}Info.kt` | `OrderInfo.kt` |
| Controller | `{Domain}V{N}Controller.kt` | `OrderV1Controller.kt` |
| DTO | `{Domain}V{N}Dto.kt` | `OrderV1Dto.kt` |
| API Spec | `{Domain}V{N}ApiSpec.kt` | `OrderV1ApiSpec.kt` |

### Entity Rules

- All JPA entities MUST extend `BaseEntity` (from `me.geon.domain.BaseEntity`)
- Override `guard()` for validation (called on @PrePersist/@PreUpdate)
- Use `delete()`/`restore()` for soft delete (never set `deletedAt` directly)

### API Rules

- Controllers MUST implement `{Domain}V{N}ApiSpec` interface (contains Swagger annotations)
- Return type MUST be `ApiResponse<T>`
- Use `CoreException(ErrorType, message)` for business exceptions

### Error Handling

```kotlin
// Correct
throw CoreException(ErrorType.NOT_FOUND, "Order not found: $id")

// Wrong
throw RuntimeException("Order not found")
```

Available ErrorTypes: `INTERNAL_ERROR`, `BAD_REQUEST`, `NOT_FOUND`, `CONFLICT`

### Code Quality

- Prefer `val` over `var`
- No `!!` usage (except tests)
- Use `@Transactional(readOnly = true)` for read-only methods

## Testing

- **Framework**: JUnit 5, MockK (not Mockito), Testcontainers
- **Data Generation**: Instancio
- **Naming**: Behavior-focused (Korean allowed): `` `주문 생성 시 재고 부족하면 예외 발생`() ``
- **Types**: `*Test.kt` (unit), `*IntegrationTest.kt` (integration), `*E2ETest.kt` (API)
- Tests run with `spring.profiles.active=test` and `Asia/Seoul` timezone

## Tech Stack

- Kotlin 2.0, Java 21, Spring Boot 3.4
- MySQL 8.0, Redis 7.0 (Master-Replica), Kafka 3.5.1 (KRaft)
- JPA + QueryDSL, SpringDoc OpenAPI