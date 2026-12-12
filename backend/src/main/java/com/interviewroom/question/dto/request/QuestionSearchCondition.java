package com.interviewroom.question.dto.request;

import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.QuestionType;
import jakarta.validation.constraints.Pattern;
import lombok.Setter;

@Setter
public class QuestionSearchCondition {

    public static final String LATEST = "latest";
    public static final String OLDEST = "oldest";

    private String keyword;
    private Category category;
    private Difficulty difficulty;
    private QuestionType questionType;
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
}
