package com.interviewroom.material.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.interviewroom.material.domain.LearningMaterialType;
import com.interviewroom.material.validation.HttpUrl;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.JsonNode;

public class LearningMaterialRequest {

    @NotBlank(message = "자료 제목은 필수입니다.")
    @Size(max = 255, message = "자료 제목은 255자 이하로 입력해주세요.")
    private String title;

    @NotNull(message = "자료 유형은 필수입니다.")
    private LearningMaterialType type;

    @HttpUrl
    @Size(max = 2048, message = "자료 URL은 2048자 이하로 입력해주세요.")
    private String url;

    @Size(max = 500, message = "참고 메모는 500자 이하로 입력해주세요.")
    private String note;

    public String getTitle() {
        return title;
    }

    public LearningMaterialType getType() {
        return type;
    }

    public String getUrl() {
        return url;
    }

    public String getNote() {
        return note;
    }

    @JsonSetter("type")
    private void readType(JsonNode value) {
        if (value == null || value.isNull()) {
            type = null;
            return;
        }
        if (!value.isTextual()) {
            throw new IllegalArgumentException("자료 유형은 문자열로 입력해주세요.");
        }
        type = LearningMaterialType.valueOf(value.stringValue());
    }
}
