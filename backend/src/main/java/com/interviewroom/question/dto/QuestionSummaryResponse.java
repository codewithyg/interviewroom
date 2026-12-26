package com.interviewroom.question.dto;

import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.QuestionType;

import java.util.List;
import java.util.Map;

public record QuestionSummaryResponse(
        long totalCount,
        Map<QuestionType, Long> questionTypeCounts,
        Map<Category, Long> categoryCounts,
        Map<Difficulty, Long> difficultyCounts,
        List<QuestionListResponse> recentQuestions
) {
}
