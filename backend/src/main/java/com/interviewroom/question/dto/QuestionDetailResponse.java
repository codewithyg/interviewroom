package com.interviewroom.question.dto;

import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.domain.QuestionType;
import com.interviewroom.question.domain.ReviewStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public class QuestionDetailResponse {

    private final Long id;
    private final String question;
    private final String answer;
    private final Category category;
    private final Difficulty difficulty;
    private final QuestionType questionType;
    private final boolean favorite;
    private final ReviewStatus reviewStatus;
    private final LocalDateTime lastReviewedAt;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public QuestionDetailResponse(InterviewQuestion interviewQuestion) {
        this.id = interviewQuestion.getId();
        this.question = interviewQuestion.getQuestion();
        this.answer = interviewQuestion.getAnswer();
        this.category = interviewQuestion.getCategory();
        this.difficulty = interviewQuestion.getDifficulty();
        this.questionType = interviewQuestion.getQuestionType();
        this.favorite = interviewQuestion.isFavorite();
        this.reviewStatus = interviewQuestion.getReviewStatus();
        this.lastReviewedAt = interviewQuestion.getLastReviewedAt();
        this.createdAt = interviewQuestion.getCreatedAt();
        this.updatedAt = interviewQuestion.getUpdatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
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

    @Schema(description = "시간대 오프셋이 없는 등록 시각", implementation = String.class, example = "2026-06-01T10:00:00")
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    @Schema(description = """
            마지막으로 REVIEWED 상태에 진입한 서버 시각입니다. 처음에는 null입니다.
            NOT_REVIEWED 또는 NEEDS_REVIEW에서 REVIEWED로 전환될 때 갱신됩니다.
            """, implementation = String.class, types = {"string", "null"}, example = "2026-06-01T10:30:00")
    public LocalDateTime getLastReviewedAt() {
        return lastReviewedAt;
    }

    @Schema(description = "시간대 오프셋이 없는 수정 시각", implementation = String.class, example = "2026-06-01T10:30:00")
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
