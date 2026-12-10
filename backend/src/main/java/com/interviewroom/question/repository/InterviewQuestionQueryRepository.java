package com.interviewroom.question.repository;

import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.dto.request.QuestionSearchCondition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InterviewQuestionQueryRepository {

    List<InterviewQuestion> search(QuestionSearchCondition condition);

    Page<InterviewQuestion> search(
            QuestionSearchCondition condition, Pageable pageable);
}
