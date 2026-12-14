package com.interviewroom.question.dto.request;

import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.QuestionType;
import com.interviewroom.question.domain.ReviewStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Setter;

@Setter
public class QuestionSearchCondition {

    public static final String LATEST = "latest";
    public static final String OLDEST = "oldest";

    @Schema(description = "질문이나 답변에 포함된 문자열. 대소문자를 무시하며 공백만 입력하면 필터를 적용하지 않습니다.",
            example = "DI")
    private String keyword;
    @Schema(description = "카테고리가 일치하는 질문", example = "SPRING")
    private Category category;
    @Schema(description = "난이도가 일치하는 질문", example = "EASY")
    private Difficulty difficulty;
    @Schema(description = "예상 질문(EXPECTED) 또는 실제 질문(ACTUAL)", example = "EXPECTED")
    private QuestionType questionType;
    @Schema(description = """
            true는 즐겨찾기한 질문, false는 즐겨찾기하지 않은 질문을 조회합니다. 생략하거나 비워 두면 둘 다 포함합니다.
            on, yes, 1은 true와 같고 off, no, 0은 false와 같습니다.
            """, example = "false")
    private Boolean favorite;
    @Schema(description = "복습 상태가 일치하는 질문", example = "NOT_REVIEWED")
    private ReviewStatus reviewStatus;
    @Schema(description = "등록 시각과 ID 기준 내림차순(latest) 또는 오름차순(oldest). 빈 값은 400입니다.",
            allowableValues = {LATEST, OLDEST}, defaultValue = LATEST)
    @Pattern(regexp = LATEST + "|" + OLDEST)
    private String sort = LATEST;

    public String getKeyword() {
        return keyword;
    }

    public Category getCategory() {
        return category;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public String getSort() {
        return sort;
    }

    public Boolean getFavorite() {
        return favorite;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }
}
