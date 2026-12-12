package com.interviewroom.question.repository;

import com.interviewroom.question.domain.InterviewQuestion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long>, InterviewQuestionQueryRepository {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<InterviewQuestion> findForUpdateById(Long id);
}
