package com.interviewroom.global.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "애플리케이션 오류 응답")
public class ErrorResponse {

    private final int status;
    private final String message;
    private final List<FieldErrorResponse> errors;

    public ErrorResponse(int status, String message, List<FieldErrorResponse> errors) {
        this.status = status;
        this.message = message;
        this.errors = errors;
    }

    public static ErrorResponse of(int status, String message) {
        return new ErrorResponse(status, message, List.of());
    }

    public static ErrorResponse of(int status, String message, List<FieldErrorResponse> errors) {
        return new ErrorResponse(status, message, errors);
    }

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    public int getStatus() {
        return status;
    }

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    public String getMessage() {
        return message;
    }

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "필드별 검증 오류 목록. 필드 오류가 없으면 빈 배열")
    public List<FieldErrorResponse> getErrors() {
        return errors;
    }

    public static class FieldErrorResponse {

        private final String field;
        private final String message;

        public FieldErrorResponse(String field, String message) {
            this.field = field;
            this.message = message;
        }

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        public String getField() {
            return field;
        }

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        public String getMessage() {
            return message;
        }
    }
}
