package com.interviewroom.question.service;

import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.dto.QuestionCreateRequest;
import com.interviewroom.question.dto.QuestionDetailResponse;
import com.interviewroom.question.dto.QuestionFavoriteRequest;
import com.interviewroom.question.dto.QuestionListResponse;
import com.interviewroom.question.dto.QuestionReviewStatusRequest;
import com.interviewroom.question.dto.QuestionSummaryResponse;
import com.interviewroom.question.dto.QuestionUpdateRequest;
import com.interviewroom.question.dto.request.QuestionSearchCondition;
import com.interviewroom.question.exception.QuestionNotFoundException;
import com.interviewroom.question.repository.InterviewQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class QuestionService {

    private static final int RECENT_QUESTION_LIMIT = 4;

    private final InterviewQuestionRepository interviewQuestionRepository;

    public QuestionService(InterviewQuestionRepository interviewQuestionRepository) {
        this.interviewQuestionRepository = interviewQuestionRepository;
    }

    @Transactional
    public QuestionDetailResponse createQuestion(QuestionCreateRequest request) {
        InterviewQuestion interviewQuestion = new InterviewQuestion(
                request.getQuestion(),
                request.getAnswer(),
                request.getCategory(),
                request.getDifficulty(),
                request.getQuestionType()
        );

        InterviewQuestion savedQuestion = interviewQuestionRepository.save(interviewQuestion);

        return new QuestionDetailResponse(savedQuestion);
    }

    @Transactional(readOnly = true)
    public List<QuestionListResponse> getQuestions(QuestionSearchCondition condition) {
        return interviewQuestionRepository.search(condition)
                .stream()
                .map(QuestionListResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuestionSummaryResponse getQuestionSummary() {
        return new QuestionSummaryResponse(
                interviewQuestionRepository.count(),
                interviewQuestionRepository.countByQuestionType(),
                interviewQuestionRepository.countByCategory(),
                interviewQuestionRepository.countByDifficulty(),
                interviewQuestionRepository.findRecent(RECENT_QUESTION_LIMIT)
                        .stream()
                        .map(QuestionListResponse::new)
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public QuestionDetailResponse getQuestion(Long questionId) {
        InterviewQuestion interviewQuestion = findQuestionById(questionId);
        return new QuestionDetailResponse(interviewQuestion);
    }

    @Transactional(readOnly = true)
    public Page<QuestionListResponse> getQuestions(
            QuestionSearchCondition condition, Pageable pageable) {
        return interviewQuestionRepository.search(condition, pageable)
                .map(QuestionListResponse::new);
    }

    @Transactional
    public QuestionDetailResponse updateQuestion(Long questionId, QuestionUpdateRequest request) {
        InterviewQuestion interviewQuestion = findQuestionForUpdate(questionId);

        interviewQuestion.update(
                request.getQuestion(),
                request.getAnswer(),
                request.getCategory(),
                request.getDifficulty(),
                request.getQuestionType()
        );

        return new QuestionDetailResponse(interviewQuestion);
    }

    @Transactional
    public QuestionDetailResponse updateFavorite(Long questionId, QuestionFavoriteRequest request) {
        InterviewQuestion interviewQuestion = findQuestionForUpdate(questionId);
        interviewQuestion.updateFavorite(request.getFavorite());
        interviewQuestionRepository.flush();
        return new QuestionDetailResponse(interviewQuestion);
    }

    @Transactional
    public QuestionDetailResponse updateReviewStatus(Long questionId, QuestionReviewStatusRequest request) {
        InterviewQuestion interviewQuestion = findQuestionForUpdate(questionId);
        interviewQuestion.updateReviewStatus(
                request.getReviewStatus(), LocalDateTime.now().truncatedTo(ChronoUnit.MICROS)
        );
        interviewQuestionRepository.flush();
        return new QuestionDetailResponse(interviewQuestion);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        InterviewQuestion interviewQuestion = findQuestionForUpdate(questionId);
        interviewQuestionRepository.delete(interviewQuestion);
    }

    private InterviewQuestion findQuestionById(Long questionId) {
        return interviewQuestionRepository.findById(questionId)
                .orElseThrow(QuestionNotFoundException::new);
    }

    private InterviewQuestion findQuestionForUpdate(Long questionId) {
        return interviewQuestionRepository.findForUpdateById(questionId)
                .orElseThrow(QuestionNotFoundException::new);
    }
}
