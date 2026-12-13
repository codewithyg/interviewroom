package com.interviewroom.material.controller;

import com.interviewroom.global.exception.ErrorResponse;
import com.interviewroom.material.dto.LearningMaterialRequest;
import com.interviewroom.material.dto.LearningMaterialResponse;
import com.interviewroom.material.service.LearningMaterialService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Learning Material", description = "학습 자료 관리 API")
@RestController
@RequestMapping("/api/v1/learning-materials")
public class LearningMaterialController {

    private final LearningMaterialService materialService;

    public LearningMaterialController(LearningMaterialService materialService) {
        this.materialService = materialService;
    }

    @PostMapping
    public ResponseEntity<LearningMaterialResponse> createMaterial(@Valid @RequestBody LearningMaterialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materialService.createMaterial(request));
    }

    @GetMapping
    public ResponseEntity<List<LearningMaterialResponse>> getMaterials() {
        return ResponseEntity.ok(materialService.getMaterials());
    }

    @GetMapping("/{materialId}")
    public ResponseEntity<LearningMaterialResponse> getMaterial(@PathVariable Long materialId) {
        return ResponseEntity.ok(materialService.getMaterial(materialId));
    }

    @PatchMapping("/{materialId}")
    public ResponseEntity<LearningMaterialResponse> updateMaterial(
            @PathVariable Long materialId, @Valid @RequestBody LearningMaterialRequest request) {
        return ResponseEntity.ok(materialService.updateMaterial(materialId, request));
    }

    @DeleteMapping("/{materialId}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long materialId) {
        materialService.deleteMaterial(materialId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException() {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "잘못된 요청입니다."));
    }
}
