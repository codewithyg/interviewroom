package com.interviewroom.material.controller;

import com.interviewroom.global.config.OpenApiExamples;
import com.interviewroom.global.config.SpringBootErrorResponse;
import com.interviewroom.global.exception.ErrorResponse;
import com.interviewroom.material.dto.LearningMaterialRequest;
import com.interviewroom.material.dto.LearningMaterialResponse;
import com.interviewroom.material.service.LearningMaterialService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.interviewroom.global.config.SwaggerConfig.INVALID_MATERIAL_ID;
import static com.interviewroom.global.config.SwaggerConfig.MATERIAL_NOT_FOUND;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Tag(name = "Learning Material", description = "학습 자료 관리 API")
@RestController
@RequestMapping("/api/v1/learning-materials")
public class LearningMaterialController {

    private final LearningMaterialService materialService;

    public LearningMaterialController(LearningMaterialService materialService) {
        this.materialService = materialService;
    }

    @Operation(summary = "학습 자료 등록")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            examples = @ExampleObject(name = "URL 없이 책 등록", value = """
                    {"title":"이펙티브 자바","type":"BOOK","note":"아이템 17, 100쪽"}
                    """)))
    @ApiResponse(responseCode = "201", description = "자료 등록 완료", useReturnTypeSchema = true,
            content = @Content(examples = @ExampleObject(name = "URL 없이 등록한 책", value = """
                    {
                      "id": 1, "title": "이펙티브 자바", "type": "BOOK",
                      "url": null, "note": "아이템 17, 100쪽",
                      "createdAt": "2026-06-01T10:00:00", "updatedAt": "2026-06-01T10:00:00"
                    }
                    """)))
    @ApiResponse(responseCode = "400", description = """
            필드 검증에 실패하면 필드별 errors가 반환됩니다.
            잘못된 JSON 또는 지원하지 않는 자료 유형이면 errors가 빈 배열입니다.
            """, content = @Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class),
            examples = {
                    @ExampleObject(name = "잘못된 URL", value = OpenApiExamples.MATERIAL_VALIDATION),
                    @ExampleObject(name = "잘못된 본문", value = OpenApiExamples.UNREADABLE_REQUEST)
            }))
    @PostMapping
    public ResponseEntity<LearningMaterialResponse> createMaterial(@Valid @RequestBody LearningMaterialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materialService.createMaterial(request));
    }

    @Operation(summary = "학습 자료 목록 조회", description = "자료 ID의 내림차순으로 조회합니다.")
    @ApiResponse(responseCode = "200", description = "학습 자료 목록", useReturnTypeSchema = true)
    @GetMapping
    public ResponseEntity<List<LearningMaterialResponse>> getMaterials() {
        return ResponseEntity.ok(materialService.getMaterials());
    }

    @Operation(summary = "학습 자료 상세 조회")
    @ApiResponse(responseCode = "200", description = "학습 자료 상세", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = INVALID_MATERIAL_ID)
    @ApiResponse(responseCode = "404", ref = MATERIAL_NOT_FOUND)
    @GetMapping("/{materialId}")
    public ResponseEntity<LearningMaterialResponse> getMaterial(
            @Parameter(description = "학습 자료 ID", example = "1") @PathVariable Long materialId) {
        return ResponseEntity.ok(materialService.getMaterial(materialId));
    }

    @Operation(summary = "학습 자료 수정", description = """
            PATCH에서도 title과 type은 필수입니다. url과 note는 각각 생략하거나 null을 보내면
            기존 값이 비워지고 응답에서 null로 반환됩니다.
            """)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            examples = {
                    @ExampleObject(name = "자료와 URL 및 메모 수정", value = """
                            {"title":"불변 객체 강의","type":"LECTURE",
                             "url":"https://example.com/lecture","note":"12:34"}
                            """),
                    @ExampleObject(name = "URL과 메모 비우기", value = """
                            {"title":"이펙티브 자바","type":"BOOK","url":null}
                            """)
            }))
    @ApiResponse(responseCode = "200", description = "수정한 학습 자료", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = """
            필드 검증에 실패하면 필드별 errors가 반환됩니다.
            잘못된 JSON 또는 지원하지 않는 자료 유형이면 errors가 빈 배열입니다.
            자료 ID를 정수로 변환할 수 없으면 Spring Boot 기본 오류가 반환됩니다.
            """, content = @Content(mediaType = APPLICATION_JSON_VALUE,
            schema = @Schema(oneOf = {ErrorResponse.class, SpringBootErrorResponse.class}),
            examples = {
                    @ExampleObject(name = "잘못된 URL", value = OpenApiExamples.MATERIAL_VALIDATION),
                    @ExampleObject(name = "잘못된 본문", value = OpenApiExamples.UNREADABLE_REQUEST)
            }))
    @ApiResponse(responseCode = "404", ref = MATERIAL_NOT_FOUND)
    @PatchMapping("/{materialId}")
    public ResponseEntity<LearningMaterialResponse> updateMaterial(
            @Parameter(description = "학습 자료 ID", example = "1") @PathVariable Long materialId,
            @Valid @RequestBody LearningMaterialRequest request) {
        return ResponseEntity.ok(materialService.updateMaterial(materialId, request));
    }

    @Operation(summary = "학습 자료 삭제")
    @ApiResponse(responseCode = "204", description = "자료 삭제 완료. 응답 본문 없음", content = @Content)
    @ApiResponse(responseCode = "400", ref = INVALID_MATERIAL_ID)
    @ApiResponse(responseCode = "404", ref = MATERIAL_NOT_FOUND)
    @ApiResponse(responseCode = "409", description = "질문에 연결된 학습 자료를 삭제하려고 한 경우",
            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = """
                            {"status":409,"message":"질문에 연결된 학습 자료입니다. 연결을 먼저 해제해주세요.","errors":[]}
                            """)))
    @DeleteMapping("/{materialId}")
    public ResponseEntity<Void> deleteMaterial(
            @Parameter(description = "학습 자료 ID", example = "1") @PathVariable Long materialId) {
        materialService.deleteMaterial(materialId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException() {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "잘못된 요청입니다."));
    }
}
