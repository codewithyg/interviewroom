package com.interviewroom.question.controller;

import com.interviewroom.global.web.DemoWritePolicy;
import com.interviewroom.question.dto.QuestionCreateRequest;
import com.interviewroom.question.dto.QuestionDetailResponse;
import com.interviewroom.question.dto.QuestionListResponse;
import com.interviewroom.question.dto.QuestionSummaryResponse;
import com.interviewroom.question.dto.QuestionUpdateRequest;
import com.interviewroom.question.dto.request.QuestionSearchCondition;
import com.interviewroom.question.exception.InvalidQuestionPageException;
import com.interviewroom.question.service.QuestionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@RestController
@RequestMapping("/api/v1/questions")
public class QuestionController {

    private final QuestionService questionService;
    private final DemoWritePolicy demoWritePolicy;

    public QuestionController(QuestionService questionService, DemoWritePolicy demoWritePolicy) {
        this.questionService = questionService;
        this.demoWritePolicy = demoWritePolicy;
    }

    @PostMapping
    public ResponseEntity<QuestionDetailResponse> createQuestion(
            @Valid @RequestBody QuestionCreateRequest request,
            HttpServletRequest httpRequest) {
        QuestionDetailResponse response = questionService.createQuestion(request);
        demoWritePolicy.recordCreation(httpRequest, DemoWritePolicy.Resource.QUESTION, response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<QuestionListResponse>> getQuestions(
            @Valid @ModelAttribute QuestionSearchCondition condition) {
        return ResponseEntity.ok(questionService.getQuestions(condition));
    }

    @GetMapping("/summary")
    public ResponseEntity<QuestionSummaryResponse> getQuestionSummary() {
        return ResponseEntity.ok(questionService.getQuestionSummary());
    }

    @GetMapping("/{questionId}")
    public ResponseEntity<QuestionDetailResponse> getQuestion(
            @PathVariable Long questionId) {
        QuestionDetailResponse response = questionService.getQuestion(questionId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{questionId}")
    public ResponseEntity<QuestionDetailResponse> updateQuestion(
            @PathVariable Long questionId,
            @Valid @RequestBody QuestionUpdateRequest request) {
        QuestionDetailResponse response = questionService.updateQuestion(questionId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{questionId}")
    public ResponseEntity<Void> deleteQuestion(
            @PathVariable Long questionId,
            HttpServletRequest httpRequest) {
        questionService.deleteQuestion(questionId);
        demoWritePolicy.recordDeletion(httpRequest, DemoWritePolicy.Resource.QUESTION, questionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/page")
    public ResponseEntity<QuestionPageResponse> getQuestionsPage(
            @Valid @ModelAttribute QuestionSearchCondition condition,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 100
                || (long) page * size > Integer.MAX_VALUE) {
            throw new InvalidQuestionPageException();
        }

        Page<QuestionListResponse> result =
                questionService.getQuestions(condition, PageRequest.of(page, size));

        return ResponseEntity.ok(new QuestionPageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        ));
    }

    public record QuestionPageResponse(
            List<QuestionListResponse> items,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {
    }
}
