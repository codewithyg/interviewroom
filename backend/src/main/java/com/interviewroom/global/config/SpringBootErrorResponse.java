package com.interviewroom.global.config;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Spring Boot 기본 오류 응답의 JSON 본문")
public record SpringBootErrorResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-06-01T01:00:00Z") Instant timestamp,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "400") int status,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Bad Request") String error,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "요청 경로") String path
) {
}
