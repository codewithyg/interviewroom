package com.interviewroom.question.dto;

import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.domain.QuestionType;
import com.interviewroom.question.domain.ReviewStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public class QuestionListResponse {

    private final Long id;
    private final String question;
    private final Category category;
    private final Difficulty difficulty;
    private final QuestionType questionType;
    private final boolean favorite;
    private final ReviewStatus reviewStatus;
    private final LocalDateTime createAt;

    public QuestionListResponse(InterviewQuestion interviewQuestion) {
        this.id = interviewQuestion.getId();
        this.question = interviewQuestion.getQuestion();
        this.category = interviewQuestion.getCategory();
        this.difficulty = interviewQuestion.getDifficulty();
        this.questionType = interviewQuestion.getQuestionType();
        this.favorite = interviewQuestion.isFavorite();
        this.reviewStatus = interviewQuestion.getReviewStatus();
        this.createAt = interviewQuestion.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getQuestion() {
        return question;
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
    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }
}
