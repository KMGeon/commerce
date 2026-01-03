---
name: feature-scaffold
description: Generate complete 4-layer architecture code for a new domain feature. Use when users ask to create a new feature, domain, or API endpoint with full scaffolding.
---

# Feature Scaffold

Spring Kotlin 4계층 아키텍처에 맞춰 새로운 도메인 기능의 전체 코드를 생성합니다.

## 사용법

```
/feature-scaffold Order
/feature-scaffold commerce process,refund,inquiry
```

## 입력 형식

- **도메인명**: PascalCase (예: `Order`, `Payment`, `UserProfile`)
- **기능 목록** (선택): 쉼표로 구분 (예: `create,read,update,delete`)

## 생성 파일 구조

```
apps/commerce-api/src/main/kotlin/im/geon/
├── interfaces/api/{domain}/
│   ├── {Domain}V1Controller.kt
│   ├── {Domain}V1ApiSpec.kt
│   └── {Domain}V1Dto.kt
├── application/{domain}/
│   ├── {Domain}Facade.kt
│   └── {Domain}Info.kt
├── domain/{domain}/
│   ├── {Domain}Model.kt
│   ├── {Domain}Repository.kt
│   └── {Domain}Service.kt
└── infrastructure/{domain}/
    ├── {Domain}RepositoryImpl.kt
    └── {Domain}JpaRepository.kt

apps/commerce-api/src/test/kotlin/im/geon/
├── domain/{domain}/
│   ├── {Domain}ModelTest.kt
│   └── {Domain}ServiceIntegrationTest.kt
└── interfaces/api/
    └── {Domain}V1ApiE2ETest.kt
```

## 실행 워크플로우

1. **입력 파싱**: 도메인명과 기능 목록 추출
2. **디렉토리 생성**: 각 레이어별 패키지 디렉토리 생성
3. **코드 생성**: 템플릿 기반으로 모든 파일 생성
4. **검증**: ktlintFormat 실행

---

## 코드 템플릿

### 1. Domain Layer

#### {Domain}Model.kt

```kotlin
package im.geon.domain.{domain}

import im.geon.domain.BaseEntity
import im.geon.support.error.CoreException
import im.geon.support.error.ErrorType
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "{table_name}")
class {Domain}Model(
    name: String,
) : BaseEntity() {
    var name: String = name
        protected set

    init {
        if (name.isBlank()) throw CoreException(ErrorType.BAD_REQUEST, "이름은 비어있을 수 없습니다.")
    }

    fun update(newName: String) {
        if (newName.isBlank()) throw CoreException(ErrorType.BAD_REQUEST, "이름은 비어있을 수 없습니다.")
        this.name = newName
    }
}
```

#### {Domain}Repository.kt

```kotlin
package im.geon.domain.{domain}

interface {Domain}Repository {
    fun find(id: Long): {Domain}Model?
    fun findAll(): List<{Domain}Model>
    fun save(model: {Domain}Model): {Domain}Model
    fun delete(id: Long)
}
```

#### {Domain}Service.kt

```kotlin
package im.geon.domain.{domain}

import im.geon.support.error.CoreException
import im.geon.support.error.ErrorType
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class {Domain}Service(
    private val {domain}Repository: {Domain}Repository,
) {
    @Transactional(readOnly = true)
    fun get{Domain}(id: Long): {Domain}Model {
        return {domain}Repository.find(id)
            ?: throw CoreException(ErrorType.NOT_FOUND, "[id = $id] {Domain}을(를) 찾을 수 없습니다.")
    }

    @Transactional(readOnly = true)
    fun getAll{Domain}s(): List<{Domain}Model> {
        return {domain}Repository.findAll()
    }

    @Transactional
    fun create{Domain}(name: String): {Domain}Model {
        val model = {Domain}Model(name = name)
        return {domain}Repository.save(model)
    }

    @Transactional
    fun update{Domain}(id: Long, name: String): {Domain}Model {
        val model = get{Domain}(id)
        model.update(name)
        return {domain}Repository.save(model)
    }

    @Transactional
    fun delete{Domain}(id: Long) {
        get{Domain}(id) // 존재 확인
        {domain}Repository.delete(id)
    }
}
```

---

### 2. Application Layer

#### {Domain}Facade.kt

```kotlin
package im.geon.application.{domain}

import im.geon.domain.{domain}.{Domain}Service
import org.springframework.stereotype.Component

@Component
class {Domain}Facade(
    private val {domain}Service: {Domain}Service,
) {
    fun get{Domain}(id: Long): {Domain}Info {
        return {domain}Service.get{Domain}(id)
            .let { {Domain}Info.from(it) }
    }

    fun getAll{Domain}s(): List<{Domain}Info> {
        return {domain}Service.getAll{Domain}s()
            .map { {Domain}Info.from(it) }
    }

    fun create{Domain}(name: String): {Domain}Info {
        return {domain}Service.create{Domain}(name)
            .let { {Domain}Info.from(it) }
    }

    fun update{Domain}(id: Long, name: String): {Domain}Info {
        return {domain}Service.update{Domain}(id, name)
            .let { {Domain}Info.from(it) }
    }

    fun delete{Domain}(id: Long) {
        {domain}Service.delete{Domain}(id)
    }
}
```

#### {Domain}Info.kt

```kotlin
package im.geon.application.{domain}

import im.geon.domain.{domain}.{Domain}Model

data class {Domain}Info(
    val id: Long,
    val name: String,
) {
    companion object {
        fun from(model: {Domain}Model): {Domain}Info {
            return {Domain}Info(
                id = model.id,
                name = model.name,
            )
        }
    }
}
```

---

### 3. Interfaces Layer

#### {Domain}V1Controller.kt

```kotlin
package im.geon.interfaces.api.{domain}

import im.geon.application.{domain}.{Domain}Facade
import im.geon.interfaces.api.ApiResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/{domain}s")
class {Domain}V1Controller(
    private val {domain}Facade: {Domain}Facade,
) : {Domain}V1ApiSpec {

    @GetMapping("/{id}")
    override fun get{Domain}(
        @PathVariable id: Long,
    ): ApiResponse<{Domain}V1Dto.{Domain}Response> {
        return {domain}Facade.get{Domain}(id)
            .let { {Domain}V1Dto.{Domain}Response.from(it) }
            .let { ApiResponse.success(it) }
    }

    @GetMapping
    override fun getAll{Domain}s(): ApiResponse<List<{Domain}V1Dto.{Domain}Response>> {
        return {domain}Facade.getAll{Domain}s()
            .map { {Domain}V1Dto.{Domain}Response.from(it) }
            .let { ApiResponse.success(it) }
    }

    @PostMapping
    override fun create{Domain}(
        @Valid @RequestBody request: {Domain}V1Dto.Create{Domain}Request,
    ): ApiResponse<{Domain}V1Dto.{Domain}Response> {
        return {domain}Facade.create{Domain}(request.name)
            .let { {Domain}V1Dto.{Domain}Response.from(it) }
            .let { ApiResponse.success(it) }
    }

    @PutMapping("/{id}")
    override fun update{Domain}(
        @PathVariable id: Long,
        @Valid @RequestBody request: {Domain}V1Dto.Update{Domain}Request,
    ): ApiResponse<{Domain}V1Dto.{Domain}Response> {
        return {domain}Facade.update{Domain}(id, request.name)
            .let { {Domain}V1Dto.{Domain}Response.from(it) }
            .let { ApiResponse.success(it) }
    }

    @DeleteMapping("/{id}")
    override fun delete{Domain}(
        @PathVariable id: Long,
    ): ApiResponse<Unit> {
        {domain}Facade.delete{Domain}(id)
        return ApiResponse.success(Unit)
    }
}
```

#### {Domain}V1ApiSpec.kt

```kotlin
package im.geon.interfaces.api.{domain}

import im.geon.interfaces.api.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag

@Tag(name = "{Domain} V1 API", description = "{Domain} API")
interface {Domain}V1ApiSpec {

    @Operation(summary = "{Domain} 조회", description = "ID로 {Domain}을(를) 조회합니다.")
    fun get{Domain}(id: Long): ApiResponse<{Domain}V1Dto.{Domain}Response>

    @Operation(summary = "{Domain} 전체 조회", description = "모든 {Domain}을(를) 조회합니다.")
    fun getAll{Domain}s(): ApiResponse<List<{Domain}V1Dto.{Domain}Response>>

    @Operation(summary = "{Domain} 생성", description = "새로운 {Domain}을(를) 생성합니다.")
    fun create{Domain}(request: {Domain}V1Dto.Create{Domain}Request): ApiResponse<{Domain}V1Dto.{Domain}Response>

    @Operation(summary = "{Domain} 수정", description = "{Domain}을(를) 수정합니다.")
    fun update{Domain}(id: Long, request: {Domain}V1Dto.Update{Domain}Request): ApiResponse<{Domain}V1Dto.{Domain}Response>

    @Operation(summary = "{Domain} 삭제", description = "{Domain}을(를) 삭제합니다.")
    fun delete{Domain}(id: Long): ApiResponse<Unit>
}
```

#### {Domain}V1Dto.kt

```kotlin
package im.geon.interfaces.api.{domain}

import im.geon.application.{domain}.{Domain}Info
import jakarta.validation.constraints.NotBlank

class {Domain}V1Dto {

    data class {Domain}Response(
        val id: Long,
        val name: String,
    ) {
        companion object {
            fun from(info: {Domain}Info): {Domain}Response {
                return {Domain}Response(
                    id = info.id,
                    name = info.name,
                )
            }
        }
    }

    data class Create{Domain}Request(
        @field:NotBlank(message = "이름은 필수입니다.")
        val name: String,
    )

    data class Update{Domain}Request(
        @field:NotBlank(message = "이름은 필수입니다.")
        val name: String,
    )
}
```

---

### 4. Infrastructure Layer

#### {Domain}RepositoryImpl.kt

```kotlin
package im.geon.infrastructure.{domain}

import im.geon.domain.{domain}.{Domain}Model
import im.geon.domain.{domain}.{Domain}Repository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component

@Component
class {Domain}RepositoryImpl(
    private val {domain}JpaRepository: {Domain}JpaRepository,
) : {Domain}Repository {

    override fun find(id: Long): {Domain}Model? {
        return {domain}JpaRepository.findByIdOrNull(id)
    }

    override fun findAll(): List<{Domain}Model> {
        return {domain}JpaRepository.findAll()
    }

    override fun save(model: {Domain}Model): {Domain}Model {
        return {domain}JpaRepository.save(model)
    }

    override fun delete(id: Long) {
        {domain}JpaRepository.deleteById(id)
    }
}
```

#### {Domain}JpaRepository.kt

```kotlin
package im.geon.infrastructure.{domain}

import im.geon.domain.{domain}.{Domain}Model
import org.springframework.data.jpa.repository.JpaRepository

interface {Domain}JpaRepository : JpaRepository<{Domain}Model, Long>
```

---

### 5. Test Templates

#### {Domain}ModelTest.kt

```kotlin
package im.geon.domain.{domain}

import im.geon.support.error.CoreException
import im.geon.support.error.ErrorType
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertThrows

class {Domain}ModelTest {

    @DisplayName("{Domain} 모델을 생성할 때,")
    @Nested
    inner class Create {

        @DisplayName("이름이 주어지면, 정상적으로 생성된다.")
        @Test
        fun creates{Domain}Model_whenNameIsProvided() {
            // arrange
            val name = "테스트"

            // act
            val model = {Domain}Model(name = name)

            // assert
            assertAll(
                { assertThat(model.name).isEqualTo(name) },
            )
        }

        @DisplayName("이름이 빈칸이면, BAD_REQUEST 예외가 발생한다.")
        @Test
        fun throwsBadRequestException_whenNameIsBlank() {
            // arrange
            val name = "   "

            // act
            val result = assertThrows<CoreException> {
                {Domain}Model(name = name)
            }

            // assert
            assertThat(result.errorType).isEqualTo(ErrorType.BAD_REQUEST)
        }
    }

    @DisplayName("{Domain} 모델을 수정할 때,")
    @Nested
    inner class Update {

        @DisplayName("새로운 이름이 주어지면, 정상적으로 수정된다.")
        @Test
        fun updates{Domain}Model_whenNewNameIsProvided() {
            // arrange
            val model = {Domain}Model(name = "기존 이름")
            val newName = "새로운 이름"

            // act
            model.update(newName)

            // assert
            assertThat(model.name).isEqualTo(newName)
        }

        @DisplayName("빈 이름이 주어지면, BAD_REQUEST 예외가 발생한다.")
        @Test
        fun throwsBadRequestException_whenNewNameIsBlank() {
            // arrange
            val model = {Domain}Model(name = "기존 이름")

            // act
            val result = assertThrows<CoreException> {
                model.update("   ")
            }

            // assert
            assertThat(result.errorType).isEqualTo(ErrorType.BAD_REQUEST)
        }
    }
}
```

#### {Domain}ServiceIntegrationTest.kt

```kotlin
package im.geon.domain.{domain}

import im.geon.infrastructure.{domain}.{Domain}JpaRepository
import im.geon.support.error.CoreException
import im.geon.support.error.ErrorType
import im.geon.utils.DatabaseCleanUp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class {Domain}ServiceIntegrationTest @Autowired constructor(
    private val {domain}Service: {Domain}Service,
    private val {domain}JpaRepository: {Domain}JpaRepository,
    private val databaseCleanUp: DatabaseCleanUp,
) {

    @AfterEach
    fun tearDown() {
        databaseCleanUp.truncateAllTables()
    }

    @DisplayName("{Domain}을(를) 조회할 때,")
    @Nested
    inner class Get {

        @DisplayName("존재하는 ID를 주면, 해당 정보를 반환한다.")
        @Test
        fun returns{Domain}Info_whenValidIdIsProvided() {
            // arrange
            val model = {domain}JpaRepository.save({Domain}Model(name = "테스트"))

            // act
            val result = {domain}Service.get{Domain}(model.id)

            // assert
            assertAll(
                { assertThat(result).isNotNull() },
                { assertThat(result.id).isEqualTo(model.id) },
                { assertThat(result.name).isEqualTo(model.name) },
            )
        }

        @DisplayName("존재하지 않는 ID를 주면, NOT_FOUND 예외가 발생한다.")
        @Test
        fun throwsException_whenInvalidIdIsProvided() {
            // arrange
            val invalidId = 999L

            // act
            val exception = assertThrows<CoreException> {
                {domain}Service.get{Domain}(invalidId)
            }

            // assert
            assertThat(exception.errorType).isEqualTo(ErrorType.NOT_FOUND)
        }
    }

    @DisplayName("{Domain}을(를) 생성할 때,")
    @Nested
    inner class Create {

        @DisplayName("유효한 이름이 주어지면, 정상적으로 생성된다.")
        @Test
        fun creates{Domain}_whenValidNameIsProvided() {
            // arrange
            val name = "새로운 항목"

            // act
            val result = {domain}Service.create{Domain}(name)

            // assert
            assertAll(
                { assertThat(result.id).isNotNull() },
                { assertThat(result.name).isEqualTo(name) },
            )
        }
    }
}
```

#### {Domain}V1ApiE2ETest.kt

```kotlin
package im.geon.interfaces.api.{domain}

import im.geon.domain.{domain}.{Domain}Model
import im.geon.infrastructure.{domain}.{Domain}JpaRepository
import im.geon.interfaces.api.ApiResponse
import im.geon.utils.DatabaseCleanUp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class {Domain}V1ApiE2ETest @Autowired constructor(
    private val testRestTemplate: TestRestTemplate,
    private val {domain}JpaRepository: {Domain}JpaRepository,
    private val databaseCleanUp: DatabaseCleanUp,
) {

    companion object {
        private const val BASE_URL = "/api/v1/{domain}s"
        private val ENDPOINT_GET: (Long) -> String = { id: Long -> "$BASE_URL/$id" }
    }

    @AfterEach
    fun tearDown() {
        databaseCleanUp.truncateAllTables()
    }

    @DisplayName("GET /api/v1/{domain}s/{id}")
    @Nested
    inner class Get {

        @DisplayName("존재하는 ID를 주면, 해당 정보를 반환한다.")
        @Test
        fun returns{Domain}Info_whenValidIdIsProvided() {
            // arrange
            val model = {domain}JpaRepository.save({Domain}Model(name = "테스트"))
            val requestUrl = ENDPOINT_GET(model.id)

            // act
            val responseType = object : ParameterizedTypeReference<ApiResponse<{Domain}V1Dto.{Domain}Response>>() {}
            val response = testRestTemplate.exchange(requestUrl, HttpMethod.GET, HttpEntity<Any>(Unit), responseType)

            // assert
            assertAll(
                { assertThat(response.statusCode.is2xxSuccessful).isTrue() },
                { assertThat(response.body?.data?.id).isEqualTo(model.id) },
                { assertThat(response.body?.data?.name).isEqualTo(model.name) },
            )
        }

        @DisplayName("존재하지 않는 ID를 주면, 404 NOT_FOUND 응답을 받는다.")
        @Test
        fun throwsException_whenInvalidIdIsProvided() {
            // arrange
            val invalidId = -1L
            val requestUrl = ENDPOINT_GET(invalidId)

            // act
            val responseType = object : ParameterizedTypeReference<ApiResponse<{Domain}V1Dto.{Domain}Response>>() {}
            val response = testRestTemplate.exchange(requestUrl, HttpMethod.GET, HttpEntity<Any>(Unit), responseType)

            // assert
            assertAll(
                { assertThat(response.statusCode.is4xxClientError).isTrue() },
                { assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND) },
            )
        }
    }

    @DisplayName("POST /api/v1/{domain}s")
    @Nested
    inner class Create {

        @DisplayName("유효한 요청이 주어지면, 201 응답과 함께 생성된 정보를 반환한다.")
        @Test
        fun creates{Domain}_whenValidRequestIsProvided() {
            // arrange
            val request = {Domain}V1Dto.Create{Domain}Request(name = "새로운 항목")

            // act
            val responseType = object : ParameterizedTypeReference<ApiResponse<{Domain}V1Dto.{Domain}Response>>() {}
            val response = testRestTemplate.exchange(BASE_URL, HttpMethod.POST, HttpEntity(request), responseType)

            // assert
            assertAll(
                { assertThat(response.statusCode.is2xxSuccessful).isTrue() },
                { assertThat(response.body?.data?.name).isEqualTo(request.name) },
            )
        }
    }
}
```

---

## 변수 치환 규칙

| 변수 | 설명 | 예시 |
|------|------|------|
| `{Domain}` | PascalCase 도메인명 | `Order` |
| `{domain}` | camelCase 도메인명 | `order` |
| `{table_name}` | snake_case 테이블명 | `order` |

---

## 체크리스트

생성 후 확인사항:

- [ ] 모든 파일이 올바른 패키지에 생성되었는지 확인
- [ ] Entity 필드가 도메인 요구사항에 맞게 수정되었는지 확인
- [ ] Repository 메서드가 필요한 쿼리를 모두 포함하는지 확인
- [ ] DTO 필드가 API 요구사항에 맞는지 확인
- [ ] `./gradlew ktlintFormat` 실행
- [ ] `./gradlew test` 실행하여 테스트 통과 확인
