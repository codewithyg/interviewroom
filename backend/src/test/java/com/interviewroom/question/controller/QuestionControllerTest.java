package com.interviewroom.question.controller;

import com.interviewroom.global.exception.GlobalExceptionHandler;
import com.interviewroom.global.web.DemoWritePolicy;
import com.interviewroom.question.service.QuestionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class QuestionControllerTest {
    private final DemoWritePolicy demoWritePolicy = new DemoWritePolicy(false);

    @ParameterizedTest
    @CsvSource({"latest", "oldest"})
    void passesSortToBothListQueries(String sort) throws Exception {
        QuestionService questionService = mock(QuestionService.class);
        PageRequest firstPage = PageRequest.of(0, 10);
        when(questionService.getQuestions(any())).thenReturn(List.of());
        when(questionService.getQuestions(any(), eq(firstPage))).thenReturn(Page.empty(firstPage));
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new QuestionController(questionService, demoWritePolicy)).build();

        mockMvc.perform(get("/api/v1/questions").param("sort", sort))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/questions/page").param("sort", sort))
                .andExpect(status().isOk());

        verify(questionService).getQuestions(argThat(condition -> sort.equals(condition.getSort())));
        verify(questionService).getQuestions(argThat(condition -> sort.equals(condition.getSort())), eq(firstPage));
    }

    @ParameterizedTest
    @CsvSource({
            "/api/v1/questions, unknown",
            "/api/v1/questions, ''",
            "/api/v1/questions/page, unknown",
            "/api/v1/questions/page, ''"
    })
    void rejectsUnsupportedSort(String path, String sort) throws Exception {
        QuestionService questionService = mock(QuestionService.class);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new QuestionController(questionService, demoWritePolicy))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get(path).param("sort", sort))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("sort"));
        verifyNoInteractions(questionService);
    }


    @ParameterizedTest
    @CsvSource({"-1, 10", "0, 0", "0, 101", "2147483647, 2"})
    @DisplayName("페이지 번호나 크기가 허용 범위를 벗어나면 400을 반환한다.")
    void getQuestionsPageRejectsInvalidPagination(String page, String size) throws Exception {
        // given
        QuestionService questionService = mock(QuestionService.class);
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new QuestionController(questionService, demoWritePolicy))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // when
        ResultActions result = mockMvc.perform(get("/api/v1/questions/page")
                .param("page", page)
                .param("size", size));

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("페이지 번호 또는 페이지 크기가 허용 범위를 벗어났습니다."))
                .andExpect(jsonPath("$.errors").isEmpty());
        verifyNoInteractions(questionService);
    }

    @Test
    @DisplayName("질문 등록 요청의 JSON을 읽을 수 없으면 공통 오류 본문을 반환한다.")
    void createQuestionRejectsUnreadableJson() throws Exception {
        QuestionService questionService = mock(QuestionService.class);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new QuestionController(questionService, demoWritePolicy))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(post("/api/v1/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("잘못된 요청입니다."))
                .andExpect(jsonPath("$.errors").isEmpty());
        verifyNoInteractions(questionService);
    }

    @ParameterizedTest
    @CsvSource({
            "/api/v1/questions/unknown, questionId",
            "/api/v1/questions/page?page=unknown, page",
            "/api/v1/questions/page?size=unknown, size"
    })
    @DisplayName("숫자로 변환할 수 없는 경로 또는 쿼리 파라미터는 필드 오류를 반환한다.")
    void rejectsInvalidNumericParameters(String uri, String field) throws Exception {
        QuestionService questionService = mock(QuestionService.class);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new QuestionController(questionService, demoWritePolicy))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get(uri))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("잘못된 요청입니다."))
                .andExpect(jsonPath("$.errors[0].field").value(field));
        verifyNoInteractions(questionService);
    }
}
