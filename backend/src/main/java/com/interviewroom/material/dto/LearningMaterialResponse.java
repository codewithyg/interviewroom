package com.interviewroom.material.dto;

import com.interviewroom.material.domain.LearningMaterial;
import com.interviewroom.material.domain.LearningMaterialType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record LearningMaterialResponse(
        Long id,
        String title,
        LearningMaterialType type,
        @Schema(types = {"string", "null"}, example = "https://example.com/lecture") String url,
        @Schema(types = {"string", "null"}, example = "아이템 17, 100쪽") String note,
        @Schema(description = "시간대 오프셋이 없는 등록 시각",
                implementation = String.class, example = "2026-06-01T10:00:00") LocalDateTime createdAt,
        @Schema(description = "시간대 오프셋이 없는 수정 시각",
                implementation = String.class, example = "2026-06-01T10:30:00") LocalDateTime updatedAt
) {

    public LearningMaterialResponse(LearningMaterial material) {
        this(material.getId(), material.getTitle(), material.getType(), material.getUrl(), material.getNote(),
                material.getCreatedAt(), material.getUpdatedAt());
    }
}
