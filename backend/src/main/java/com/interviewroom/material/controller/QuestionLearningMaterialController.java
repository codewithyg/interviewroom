package com.interviewroom.material.controller;

import com.interviewroom.global.exception.ErrorResponse;
import com.interviewroom.material.dto.LearningMaterialResponse;
import com.interviewroom.material.service.QuestionLearningMaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.interviewroom.global.config.SwaggerConfig.INVALID_QUESTION_ID;
import static com.interviewroom.global.config.SwaggerConfig.INVALID_QUESTION_OR_MATERIAL_ID;
import static com.interviewroom.global.config.SwaggerConfig.QUESTION_NOT_FOUND;
import static com.interviewroom.global.config.SwaggerConfig.QUESTION_OR_MATERIAL_NOT_FOUND;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Tag(name = "Learning Material")
@RestController
@RequestMapping("/api/v1/questions/{questionId}/learning-materials")
public class QuestionLearningMaterialController {

    private final QuestionLearningMaterialService materialService;

    public QuestionLearningMaterialController(QuestionLearningMaterialService materialService) {
        this.materialService = materialService;
    }

    @Operation(summary = "질문에 연결된 학습 자료 조회",
            description = "자료를 연결한 순서로 조회합니다. 연결된 자료가 없으면 빈 배열을 반환합니다.")
    @ApiResponse(responseCode = "200", description = "질문에 연결된 학습 자료 목록", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = INVALID_QUESTION_ID)
    @ApiResponse(responseCode = "404", ref = QUESTION_NOT_FOUND)
    @GetMapping
    public ResponseEntity<List<LearningMaterialResponse>> getMaterials(
            @Parameter(description = "질문 ID", example = "1") @PathVariable Long questionId) {
        return ResponseEntity.ok(materialService.getMaterials(questionId));
    }

    @Operation(summary = "질문에 학습 자료 연결", description = """
            요청 본문 없이 경로의 질문 ID와 자료 ID로 연결합니다. 질문당 최대 5개까지 연결할 수 있습니다.
            이미 연결된 자료라면 연결이 5개인 경우에도 204를 반환합니다.
            """)
    @ApiResponse(responseCode = "204", description = "연결 완료 또는 이미 연결된 자료. 응답 본문 없음", content = @Content)
    @ApiResponse(responseCode = "400", ref = INVALID_QUESTION_OR_MATERIAL_ID)
    @ApiResponse(responseCode = "404", ref = QUESTION_OR_MATERIAL_NOT_FOUND)
    @ApiResponse(responseCode = "409", description = "질문에 자료가 이미 5개 연결되어 있어 새 자료를 연결할 수 없는 경우",
            content = @Content(mediaType = APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = """
                            {"status":409,"message":"질문에는 학습 자료를 최대 5개까지 연결할 수 있습니다.","errors":[]}
                            """)))
    @PutMapping("/{materialId}")
    public ResponseEntity<Void> linkMaterial(
            @Parameter(description = "질문 ID", example = "1") @PathVariable Long questionId,
            @Parameter(description = "학습 자료 ID", example = "1") @PathVariable Long materialId) {
        materialService.linkMaterial(questionId, materialId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "질문에서 학습 자료 연결 해제", description = """
            요청 본문 없이 경로의 질문 ID와 자료 ID로 연결을 해제합니다.
            질문과 자료가 모두 존재하면 이미 해제된 경우에도 204를 반환합니다.
            """)
    @ApiResponse(responseCode = "204", description = "연결 해제 완료 또는 이미 해제된 연결. 응답 본문 없음", content = @Content)
    @ApiResponse(responseCode = "400", ref = INVALID_QUESTION_OR_MATERIAL_ID)
    @ApiResponse(responseCode = "404", ref = QUESTION_OR_MATERIAL_NOT_FOUND)
    @DeleteMapping("/{materialId}")
    public ResponseEntity<Void> unlinkMaterial(
            @Parameter(description = "질문 ID", example = "1") @PathVariable Long questionId,
            @Parameter(description = "학습 자료 ID", example = "1") @PathVariable Long materialId) {
        materialService.unlinkMaterial(questionId, materialId);
        return ResponseEntity.noContent().build();
    }
}
