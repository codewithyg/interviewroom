package com.interviewroom.question.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.interviewroom.question.domain.ReviewStatus;
import jakarta.validation.constraints.NotNull;
import tools.jackson.databind.JsonNode;

public class QuestionReviewStatusRequest {

    @NotNull(message = "복습 상태는 필수입니다.")
    private ReviewStatus reviewStatus;

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    @JsonSetter("reviewStatus")
    private void readReviewStatus(JsonNode value) {
        if (value == null || value.isNull()) {
            reviewStatus = null;
            return;
        }
        if (!value.isTextual()) {
            throw new IllegalArgumentException("복습 상태는 문자열로 입력해주세요.");
        }
        reviewStatus = ReviewStatus.valueOf(value.stringValue());
    }
}
