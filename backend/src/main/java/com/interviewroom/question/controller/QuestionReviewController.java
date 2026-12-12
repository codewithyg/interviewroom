package com.interviewroom.question.controller;

import com.interviewroom.global.exception.ErrorResponse;
import com.interviewroom.question.dto.QuestionDetailResponse;
import com.interviewroom.question.dto.QuestionFavoriteRequest;
import com.interviewroom.question.dto.QuestionReviewStatusRequest;
import com.interviewroom.question.service.QuestionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Interview Question")
@RestController
@RequestMapping("/api/v1/questions/{questionId}")
public class QuestionReviewController {

    private final QuestionService questionService;

    public QuestionReviewController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PatchMapping("/favorite")
    public ResponseEntity<QuestionDetailResponse> updateFavorite(
            @PathVariable Long questionId, @Valid @RequestBody QuestionFavoriteRequest request) {
        return ResponseEntity.ok(questionService.updateFavorite(questionId, request));
    }

    @PatchMapping("/review-status")
    public ResponseEntity<QuestionDetailResponse> updateReviewStatus(
            @PathVariable Long questionId, @Valid @RequestBody QuestionReviewStatusRequest request) {
        return ResponseEntity.ok(questionService.updateReviewStatus(questionId, request));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException() {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "잘못된 요청입니다."));
    }
}
