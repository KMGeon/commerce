package im.geon.interfaces.api.example

import im.geon.interfaces.api.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.tags.Tag

@Tag(name = "Example V1 API", description = "예시 API 입니다.")
interface ExampleV1ApiSpec {
    @Operation(
        summary = "예시 조회",
        description = "ID로 예시를 조회합니다.",
    )
    fun getExample(
        @Schema(name = "예시 ID", description = "조회할 예시의 ID")
        exampleId: Long,
    ): ApiResponse<ExampleV1Dto.ExampleResponse>
}
