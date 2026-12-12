package com.interviewroom.question.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.NotNull;
import tools.jackson.databind.JsonNode;

public class QuestionFavoriteRequest {

    @NotNull(message = "즐겨찾기 값은 필수입니다.")
    private Boolean favorite;

    public Boolean getFavorite() {
        return favorite;
    }

    @JsonSetter("favorite")
    private void readFavorite(JsonNode value) {
        if (value == null || value.isNull()) {
            favorite = null;
            return;
        }
        if (!value.isBoolean()) {
            throw new IllegalArgumentException("즐겨찾기 값은 불리언으로 입력해주세요.");
        }
        favorite = value.booleanValue();
    }
}
