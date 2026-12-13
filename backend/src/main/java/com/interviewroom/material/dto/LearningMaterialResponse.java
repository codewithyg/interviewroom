package com.interviewroom.material.dto;

import com.interviewroom.material.domain.LearningMaterial;
import com.interviewroom.material.domain.LearningMaterialType;

import java.time.LocalDateTime;

public record LearningMaterialResponse(
        Long id,
        String title,
        LearningMaterialType type,
        String url,
        String note,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public LearningMaterialResponse(LearningMaterial material) {
        this(material.getId(), material.getTitle(), material.getType(), material.getUrl(), material.getNote(),
                material.getCreatedAt(), material.getUpdatedAt());
    }
}
