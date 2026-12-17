package com.interviewroom.material.controller;

import com.interviewroom.material.dto.LearningMaterialRequest;
import com.interviewroom.material.dto.LearningMaterialResponse;
import com.interviewroom.material.service.LearningMaterialService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<LearningMaterialResponse> getMaterial(
            @PathVariable Long materialId) {
        return ResponseEntity.ok(materialService.getMaterial(materialId));
    }

    @PatchMapping("/{materialId}")
    public ResponseEntity<LearningMaterialResponse> updateMaterial(
            @PathVariable Long materialId,
            @Valid @RequestBody LearningMaterialRequest request) {
        return ResponseEntity.ok(materialService.updateMaterial(materialId, request));
    }

    @DeleteMapping("/{materialId}")
    public ResponseEntity<Void> deleteMaterial(
            @PathVariable Long materialId) {
        materialService.deleteMaterial(materialId);
        return ResponseEntity.noContent().build();
    }
}
