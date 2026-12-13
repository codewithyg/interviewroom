package com.interviewroom.material.controller;

import com.interviewroom.material.dto.LearningMaterialResponse;
import com.interviewroom.material.service.QuestionLearningMaterialService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Learning Material")
@RestController
@RequestMapping("/api/v1/questions/{questionId}/learning-materials")
public class QuestionLearningMaterialController {

    private final QuestionLearningMaterialService materialService;

    public QuestionLearningMaterialController(QuestionLearningMaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public ResponseEntity<List<LearningMaterialResponse>> getMaterials(@PathVariable Long questionId) {
        return ResponseEntity.ok(materialService.getMaterials(questionId));
    }

    @PutMapping("/{materialId}")
    public ResponseEntity<Void> linkMaterial(@PathVariable Long questionId, @PathVariable Long materialId) {
        materialService.linkMaterial(questionId, materialId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{materialId}")
    public ResponseEntity<Void> unlinkMaterial(@PathVariable Long questionId, @PathVariable Long materialId) {
        materialService.unlinkMaterial(questionId, materialId);
        return ResponseEntity.noContent().build();
    }
}
