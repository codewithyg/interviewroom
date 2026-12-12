package com.interviewroom.question.domain;

import com.interviewroom.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

@Entity
@Table(name = "interview_questions")
public class InterviewQuestion extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String question;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Difficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private QuestionType questionType;

    @Column(nullable = false)
    @ColumnDefault("false")
    private boolean favorite = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false, length = 30)
    @ColumnDefault("'NOT_REVIEWED'")
    private ReviewStatus reviewStatus = ReviewStatus.NOT_REVIEWED;

    @Column(name = "last_reviewed_at")
    private LocalDateTime lastReviewedAt;

    protected InterviewQuestion() {
    }

    public InterviewQuestion(String question, String answer, Category category, Difficulty difficulty, QuestionType questionType) {
        this.question = question;
        this.answer = answer;
        this.category = category;
        this.difficulty = difficulty;
        this.questionType = questionType;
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

    public boolean isFavorite() {
        return favorite;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    public LocalDateTime getLastReviewedAt() {
        return lastReviewedAt;
    }

    public void updateFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public void updateReviewStatus(ReviewStatus reviewStatus, LocalDateTime reviewedAt) {
        if (this.reviewStatus != ReviewStatus.REVIEWED && reviewStatus == ReviewStatus.REVIEWED) {
            this.lastReviewedAt = reviewedAt;
        }
        this.reviewStatus = reviewStatus;
    }

    public void update(String question, String answer, Category category, Difficulty difficulty, QuestionType questionType) {
        this.question = question;
        this.answer = answer;
        this.category = category;
        this.difficulty = difficulty;
        this.questionType = questionType;
    }
}
