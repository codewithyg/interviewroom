package com.interviewroom.question.controller;

import com.interviewroom.question.service.QuestionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class QuestionControllerTest {

    @ParameterizedTest
    @CsvSource({"-1, 10", "0, 0", "0, 101", "2147483647, 2"})
    @DisplayName("페이지 번호나 크기가 허용 범위를 벗어나면 400을 반환한다.")
    void getQuestionsPageRejectsInvalidPagination(String page, String size) throws Exception {
        // given
        QuestionService questionService = mock(QuestionService.class);
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new QuestionController(questionService))
                .build();

        // when
        ResultActions result = mockMvc.perform(get("/api/v1/questions/page")
                .param("page", page)
                .param("size", size));

        // then
        result.andExpect(status().isBadRequest());
        verifyNoInteractions(questionService);
    }
}
