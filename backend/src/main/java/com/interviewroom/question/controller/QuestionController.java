package com.interviewroom.question.controller;

import com.interviewroom.global.config.OpenApiExamples;
import com.interviewroom.global.config.SpringBootErrorResponse;
import com.interviewroom.global.exception.ErrorResponse;
import com.interviewroom.question.dto.QuestionCreateRequest;
import com.interviewroom.question.dto.QuestionDetailResponse;
import com.interviewroom.question.dto.QuestionListResponse;
import com.interviewroom.question.dto.QuestionUpdateRequest;
import com.interviewroom.question.dto.request.QuestionSearchCondition;
import com.interviewroom.question.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static com.interviewroom.global.config.SwaggerConfig.INVALID_QUESTION_ID;
import static com.interviewroom.global.config.SwaggerConfig.QUESTION_NOT_FOUND;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Tag(
        name = "Interview Question",
        description = "면접 질문 관리, 검색·페이징, 즐겨찾기와 복습 상태 변경 API"
)
@RestController
@RequestMapping("/api/v1/questions")
public class QuestionController {

    private final QuestionService questionService;


    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Operation(summary = "질문 등록",
            description = "새 질문은 favorite=false, reviewStatus=NOT_REVIEWED, lastReviewedAt=null로 등록됩니다.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            examples = @ExampleObject(name = "Spring 질문 등록", value = """
                    {
                      "question": "스프링에서 의존성 주입이란 무엇인가요?",
                      "answer": "객체에 필요한 의존성을 외부에서 전달하는 방식입니다.",
                      "category": "SPRING",
                      "difficulty": "NORMAL",
                      "questionType": "EXPECTED"
                    }
                    """)))
    @ApiResponse(responseCode = "201", description = "질문 등록 완료", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = """
            필드 검증에 실패하면 errors 배열을 포함한 오류가 반환됩니다.
            본문을 읽을 수 없으면 Spring Boot 기본 오류가 반환됩니다.
            """, content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(oneOf = {ErrorResponse.class, SpringBootErrorResponse.class}),
            examples = {
                    @ExampleObject(name = "필수 필드 누락", value = OpenApiExamples.QUESTION_VALIDATION),
                    @ExampleObject(name = "잘못된 JSON", value = """
                            {"timestamp":"2026-06-01T01:00:00Z","status":400,"error":"Bad Request",
                             "path":"/api/v1/questions"}
                            """)
            }))
    @PostMapping
    public ResponseEntity<QuestionDetailResponse> createQuestion(@Valid @RequestBody QuestionCreateRequest request) {
        QuestionDetailResponse response = questionService.createQuestion(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "질문 목록 조회", description = """
            입력한 필터를 모두 만족하는 질문을 배열로 반환합니다. 검색 결과가 없으면 빈 배열을 반환합니다.

            예시: `GET /api/v1/questions?keyword=DI&category=SPRING&difficulty=EASY&questionType=EXPECTED&sort=latest`
            """)
    @ApiResponse(responseCode = "200", description = "질문 목록", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "지원하지 않는 검색 조건 또는 정렬 값",
            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(name = "잘못된 정렬 값", value = OpenApiExamples.SEARCH_VALIDATION)))
    @GetMapping
    public ResponseEntity<List<QuestionListResponse>> getQuestions(
            @ParameterObject @Valid @ModelAttribute QuestionSearchCondition condition) {
        return ResponseEntity.ok(questionService.getQuestions(condition));
    }

    @Operation(summary = "질문 상세 조회")
    @ApiResponse(responseCode = "200", description = "질문 상세", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = INVALID_QUESTION_ID)
    @ApiResponse(responseCode = "404", ref = QUESTION_NOT_FOUND)
    @GetMapping("/{questionId}")
    public ResponseEntity<QuestionDetailResponse> getQuestion(
            @Parameter(description = "질문 ID", example = "1") @PathVariable Long questionId) {
        QuestionDetailResponse response = questionService.getQuestion(questionId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "질문 수정")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            examples = @ExampleObject(name = "Java 질문 수정", value = """
                    {
                      "question": "자바 제네릭의 타입 소거란 무엇인가요?",
                      "answer": "컴파일 시 제네릭 타입 정보를 지우고 필요한 형변환을 추가하는 과정입니다.",
                      "category": "JAVA",
                      "difficulty": "HARD",
                      "questionType": "ACTUAL"
                    }
                    """)))
    @ApiResponse(responseCode = "200", description = "수정한 질문 상세", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = """
            필드 검증에 실패하면 errors 배열을 포함한 오류가 반환됩니다.
            본문을 읽을 수 없거나 질문 ID를 정수로 변환할 수 없으면 Spring Boot 기본 오류가 반환됩니다.
            """, content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(oneOf = {ErrorResponse.class, SpringBootErrorResponse.class}),
            examples = {
                    @ExampleObject(name = "필수 필드 누락", value = OpenApiExamples.QUESTION_VALIDATION),
                    @ExampleObject(name = "잘못된 JSON", value = """
                            {"timestamp":"2026-06-01T01:00:00Z","status":400,"error":"Bad Request",
                             "path":"/api/v1/questions/1"}
                            """)
            }))
    @ApiResponse(responseCode = "404", ref = QUESTION_NOT_FOUND)
    @PatchMapping("/{questionId}")
    public ResponseEntity<QuestionDetailResponse> updateQuestion(
            @Parameter(description = "질문 ID", example = "1") @PathVariable Long questionId,
            @Valid @RequestBody QuestionUpdateRequest request) {
        QuestionDetailResponse response = questionService.updateQuestion(questionId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "질문 삭제", description = "질문을 삭제하면 그 질문에 연결된 학습 자료의 연결도 해제됩니다.")
    @ApiResponse(responseCode = "204", description = "질문 삭제 완료. 응답 본문 없음", content = @Content)
    @ApiResponse(responseCode = "400", ref = INVALID_QUESTION_ID)
    @ApiResponse(responseCode = "404", ref = QUESTION_NOT_FOUND)
    @DeleteMapping("/{questionId}")
    public ResponseEntity<Void> deleteQuestion(
            @Parameter(description = "질문 ID", example = "1") @PathVariable Long questionId) {
        questionService.deleteQuestion(questionId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "질문 목록을 페이지로 조회", description = """
            입력한 필터를 모두 적용하고, 필터에 일치하는 전체 건수와 페이지 수를 함께 반환합니다.
            마지막 페이지를 넘겨 조회하면 items는 빈 배열이고 전체 건수와 페이지 수는 유지됩니다.

            예시: `GET /api/v1/questions/page?keyword=DI&category=SPRING&difficulty=EASY&questionType=EXPECTED&favorite=false&reviewStatus=NOT_REVIEWED&sort=oldest&page=0&size=10`
            """)
    @ApiResponse(responseCode = "200", description = "질문 페이지", useReturnTypeSchema = true,
            content = @Content(examples = @ExampleObject(name = "복합 필터 검색 결과", value = """
                    {
                      "items": [
                        {
                          "id": 4,
                          "question": "Spring에서 DI란 무엇인가요?",
                          "category": "SPRING",
                          "difficulty": "EASY",
                          "questionType": "EXPECTED",
                          "favorite": false,
                          "reviewStatus": "NOT_REVIEWED",
                          "createAt": "2026-06-01T10:00:00"
                        }
                      ],
                      "page": 0,
                      "size": 10,
                      "totalElements": 1,
                      "totalPages": 1
                    }
                    """)))
    @ApiResponse(responseCode = "400", description = """
            검색 조건 검증에 실패하면 errors 배열을 포함한 오류가 반환됩니다.
            page 또는 size를 정수로 변환할 수 없거나 허용 범위를 벗어나면 Spring Boot 기본 오류가 반환됩니다.
            """, content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(oneOf = {ErrorResponse.class, SpringBootErrorResponse.class}),
            examples = {
                    @ExampleObject(name = "잘못된 정렬 값", value = OpenApiExamples.SEARCH_VALIDATION),
                    @ExampleObject(name = "잘못된 페이지 번호 또는 크기", value = """
                            {"timestamp":"2026-06-01T01:00:00Z","status":400,"error":"Bad Request",
                             "path":"/api/v1/questions/page"}
                            """)
            }))
    @GetMapping("/page")
    public ResponseEntity<QuestionPageResponse> getQuestionsPage(
            @ParameterObject @Valid @ModelAttribute QuestionSearchCondition condition,
            @Parameter(description = "0부터 시작하는 페이지 번호. page × size는 2147483647 이하여야 합니다.",
                    schema = @Schema(implementation = Integer.class, defaultValue = "0",
                            minimum = "0", maximum = "2147483647"))
            @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "페이지당 질문 수",
                    schema = @Schema(implementation = Integer.class, defaultValue = "10", minimum = "1", maximum = "100"))
            @RequestParam(name = "size", defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 100
                || (long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "페이지 번호 또는 페이지 크기가 허용 범위를 벗어났습니다."
            );
        }

        Page<QuestionListResponse> result =
                questionService.getQuestions(condition, PageRequest.of(page, size));

        return ResponseEntity.ok(new QuestionPageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        ));
    }

    @Schema(requiredProperties = {"items", "page", "size", "totalElements", "totalPages"})
    public record QuestionPageResponse(
            List<QuestionListResponse> items,
            @Schema(description = "0부터 시작하는 요청 페이지 번호") int page,
            @Schema(description = "요청한 페이지 크기") int size,
            @Schema(description = "필터에 일치하는 전체 질문 수") long totalElements,
            @Schema(description = "필터에 일치하는 결과의 전체 페이지 수") int totalPages
    ) {
    }
}
