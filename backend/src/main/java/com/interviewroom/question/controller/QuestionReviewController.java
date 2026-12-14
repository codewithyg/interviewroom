package com.interviewroom.question.controller;

import com.interviewroom.global.config.OpenApiExamples;
import com.interviewroom.global.config.SpringBootErrorResponse;
import com.interviewroom.global.exception.ErrorResponse;
import com.interviewroom.question.dto.QuestionDetailResponse;
import com.interviewroom.question.dto.QuestionFavoriteRequest;
import com.interviewroom.question.dto.QuestionReviewStatusRequest;
import com.interviewroom.question.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.interviewroom.global.config.SwaggerConfig.QUESTION_NOT_FOUND;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Tag(name = "Interview Question")
@RestController
@RequestMapping("/api/v1/questions/{questionId}")
public class QuestionReviewController {

    private final QuestionService questionService;

    public QuestionReviewController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Operation(summary = "질문 즐겨찾기 변경", description = """
            favorite에 JSON 불리언 true를 보내면 즐겨찾기에 추가하고 false를 보내면 해제합니다.
            favorite를 생략하거나 null을 보내면 400과 favorite 필드 오류가 반환됩니다.
            """)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            examples = {
                    @ExampleObject(name = "즐겨찾기 설정", value = "{\"favorite\":true}"),
                    @ExampleObject(name = "즐겨찾기 해제", value = "{\"favorite\":false}")
            }))
    @ApiResponse(responseCode = "200", description = "즐겨찾기를 변경한 질문 상세", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = """
            favorite 누락 또는 null은 필드 오류로 반환됩니다. 잘못된 JSON이나 불리언 이외의 값은 errors가 빈 배열입니다.
            질문 ID를 정수로 변환할 수 없으면 Spring Boot 기본 오류가 반환됩니다.
            """, content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(oneOf = {ErrorResponse.class, SpringBootErrorResponse.class}),
            examples = {
                    @ExampleObject(name = "favorite 누락", value = """
                            {"status":400,"message":"잘못된 요청입니다.","errors":[
                              {"field":"favorite","message":"즐겨찾기 값은 필수입니다."}
                            ]}
                            """),
                    @ExampleObject(name = "잘못된 본문", value = OpenApiExamples.UNREADABLE_REQUEST)
            }))
    @ApiResponse(responseCode = "404", ref = QUESTION_NOT_FOUND)
    @PatchMapping("/favorite")
    public ResponseEntity<QuestionDetailResponse> updateFavorite(
            @Parameter(description = "질문 ID", example = "1") @PathVariable Long questionId,
            @Valid @RequestBody QuestionFavoriteRequest request) {
        return ResponseEntity.ok(questionService.updateFavorite(questionId, request));
    }

    @Operation(summary = "질문 복습 상태 변경", description = """
            reviewStatus를 생략하거나 null을 보내면 400 필드 오류가 반환됩니다.
            lastReviewedAt의 초기값은 null이며, NOT_REVIEWED 또는 NEEDS_REVIEW에서 REVIEWED로
            전환될 때만 서버 시각으로 갱신됩니다.
            """)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            examples = {
                    @ExampleObject(name = "복습 필요", value = "{\"reviewStatus\":\"NEEDS_REVIEW\"}"),
                    @ExampleObject(name = "복습 완료", value = "{\"reviewStatus\":\"REVIEWED\"}")
            }))
    @ApiResponse(responseCode = "200", description = "복습 상태를 변경한 질문 상세", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = """
            reviewStatus 누락 또는 null은 필드 오류로 반환됩니다. 잘못된 JSON이나 지원하지 않는 상태 값은 errors가 빈 배열입니다.
            질문 ID를 정수로 변환할 수 없으면 Spring Boot 기본 오류가 반환됩니다.
            """, content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(oneOf = {ErrorResponse.class, SpringBootErrorResponse.class}),
            examples = {
                    @ExampleObject(name = "reviewStatus 누락", value = """
                            {"status":400,"message":"잘못된 요청입니다.","errors":[
                              {"field":"reviewStatus","message":"복습 상태는 필수입니다."}
                            ]}
                            """),
                    @ExampleObject(name = "잘못된 본문", value = OpenApiExamples.UNREADABLE_REQUEST)
            }))
    @ApiResponse(responseCode = "404", ref = QUESTION_NOT_FOUND)
    @PatchMapping("/review-status")
    public ResponseEntity<QuestionDetailResponse> updateReviewStatus(
            @Parameter(description = "질문 ID", example = "1") @PathVariable Long questionId,
            @Valid @RequestBody QuestionReviewStatusRequest request) {
        return ResponseEntity.ok(questionService.updateReviewStatus(questionId, request));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException() {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "잘못된 요청입니다."));
    }
}
