package com.interviewroom.question.repository;

import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.domain.QuestionType;
import com.interviewroom.question.dto.request.QuestionSearchCondition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface InterviewQuestionQueryRepository {

    List<InterviewQuestion> search(QuestionSearchCondition condition);

    Page<InterviewQuestion> search(
            QuestionSearchCondition condition, Pageable pageable);

    Map<QuestionType, Long> countByQuestionType();

    Map<Category, Long> countByCategory();

    Map<Difficulty, Long> countByDifficulty();

    List<InterviewQuestion> findRecent(int limit);
}
