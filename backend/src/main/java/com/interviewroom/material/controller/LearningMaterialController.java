package com.interviewroom.material.controller;

import com.interviewroom.material.dto.LearningMaterialRequest;
import com.interviewroom.material.dto.LearningMaterialResponse;
import com.interviewroom.material.exception.InvalidLearningMaterialPageException;
import com.interviewroom.material.service.LearningMaterialService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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

    @GetMapping("/page")
    public ResponseEntity<LearningMaterialPageResponse> getMaterialsPage(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 100
                || (long) page * size > Integer.MAX_VALUE) {
            throw new InvalidLearningMaterialPageException();
        }

        Page<LearningMaterialResponse> result = materialService.getMaterials(PageRequest.of(page, size));

        return ResponseEntity.ok(new LearningMaterialPageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        ));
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

    public record LearningMaterialPageResponse(
            List<LearningMaterialResponse> items,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {
    }
}
