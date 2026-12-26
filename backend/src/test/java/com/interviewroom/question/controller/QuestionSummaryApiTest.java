package com.interviewroom.question.controller;

import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.domain.QuestionType;
import com.interviewroom.question.domain.ReviewStatus;
import com.interviewroom.question.repository.InterviewQuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:question-summary-api")
@ActiveProfiles("test")
@AutoConfigureMockMvc
class QuestionSummaryApiTest {

    private static final String QUESTIONS = "/api/v1/questions";
    private static final String SUMMARY = QUESTIONS + "/summary";
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 26, 10, 0);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InterviewQuestionRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void clearQuestions() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("질문이 없으면 모든 분류의 건수가 0이고 최근 질문은 빈 배열이다.")
    void returnsEmptySummary() throws Exception {
        var result = mockMvc.perform(get(SUMMARY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(0))
                .andExpect(jsonPath("$.recentQuestions").isArray())
                .andExpect(jsonPath("$.recentQuestions").isEmpty());

        for (QuestionType type : QuestionType.values()) {
            result.andExpect(jsonPath("$.questionTypeCounts." + type.name()).value(0));
        }
        for (Category category : Category.values()) {
            result.andExpect(jsonPath("$.categoryCounts." + category.name()).value(0));
        }
        for (Difficulty difficulty : Difficulty.values()) {
            result.andExpect(jsonPath("$.difficultyCounts." + difficulty.name()).value(0));
        }
    }

    @Test
    @DisplayName("최근 질문에서 제외된 오래된 질문까지 전체 집계에 포함한다.")
    void countsAllQuestionsByTypeCategoryAndDifficulty() throws Exception {
        saveAt(CREATED_AT.minusDays(1), Category.JPA, Difficulty.HARD, QuestionType.ACTUAL);
        saveAt(CREATED_AT, Category.JAVA, Difficulty.EASY, QuestionType.EXPECTED);
        saveAt(CREATED_AT, Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED);
        saveAt(CREATED_AT, Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED);
        saveAt(CREATED_AT, Category.SPRING, Difficulty.EASY, QuestionType.EXPECTED);

        mockMvc.perform(get(SUMMARY))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                            "totalCount": 5,
                            "questionTypeCounts": {"EXPECTED": 4, "ACTUAL": 1},
                            "categoryCounts": {
                                "JAVA": 1, "SPRING": 3, "JPA": 1, "DATABASE": 0,
                                "NETWORK": 0, "OS": 0, "PROJECT": 0
                            },
                            "difficultyCounts": {"EASY": 2, "NORMAL": 2, "HARD": 1}
                        }
                        """))
                .andExpect(jsonPath("$.recentQuestions.length()").value(4))
                .andExpect(jsonPath("$.recentQuestions[?(@.category == 'JPA')]").isEmpty());
    }

    @Test
    @DisplayName("등록 시각 내림차순으로 최대 4개를 반환하고 같은 시각에는 ID가 큰 질문이 먼저 온다.")
    void limitsRecentQuestionsOrderedByCreatedAtThenIdDescending() throws Exception {
        long latest = saveAt(CREATED_AT.plusDays(1));
        long first = saveAt(CREATED_AT);
        long second = saveAt(CREATED_AT);
        long third = saveAt(CREATED_AT);
        saveAt(CREATED_AT.minusDays(1));

        mockMvc.perform(get(SUMMARY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recentQuestions.length()").value(4))
                .andExpect(jsonPath("$.recentQuestions[0].id").value(latest))
                .andExpect(jsonPath("$.recentQuestions[1].id").value(third))
                .andExpect(jsonPath("$.recentQuestions[2].id").value(second))
                .andExpect(jsonPath("$.recentQuestions[3].id").value(first));
    }

    @Test
    @DisplayName("질문이 하나이면 기존 목록과 동일한 필드와 값으로 한 건을 반환한다.")
    void returnsSingleQuestionWithListItemContract() throws Exception {
        InterviewQuestion question = new InterviewQuestion(
                "스프링에서 의존성 주입이란 무엇인가요?", "의존 객체를 외부에서 전달받는 방식입니다.",
                Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED
        );
        question.updateFavorite(true);
        question.updateReviewStatus(ReviewStatus.NEEDS_REVIEW, CREATED_AT);
        long id = repository.save(question).getId();
        setCreatedAt(id, CREATED_AT);

        var list = mockMvc.perform(get(QUESTIONS))
                .andExpect(status().isOk())
                .andReturn().getResponse();
        var summary = mockMvc.perform(get(SUMMARY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recentQuestions.length()").value(1))
                .andExpect(jsonPath("$.recentQuestions[0].id").value(id))
                .andExpect(jsonPath("$.recentQuestions[0].question").value(question.getQuestion()))
                .andExpect(jsonPath("$.recentQuestions[0].category").value("SPRING"))
                .andExpect(jsonPath("$.recentQuestions[0].difficulty").value("NORMAL"))
                .andExpect(jsonPath("$.recentQuestions[0].questionType").value("EXPECTED"))
                .andExpect(jsonPath("$.recentQuestions[0].favorite").value(true))
                .andExpect(jsonPath("$.recentQuestions[0].reviewStatus").value("NEEDS_REVIEW"))
                .andExpect(jsonPath("$.recentQuestions[0].createAt").value("2026-12-26T10:00:00"))
                .andReturn().getResponse();

        assertThat(objectMapper.readTree(summary.getContentAsByteArray()).get("recentQuestions"))
                .isEqualTo(objectMapper.readTree(list.getContentAsByteArray()));
    }

    private long saveAt(LocalDateTime createdAt) {
        return saveAt(createdAt, Category.JAVA, Difficulty.NORMAL, QuestionType.EXPECTED);
    }

    private long saveAt(LocalDateTime createdAt, Category category, Difficulty difficulty, QuestionType type) {
        long id = repository.save(new InterviewQuestion("질문", "답변", category, difficulty, type)).getId();
        setCreatedAt(id, createdAt);
        return id;
    }

    private void setCreatedAt(long id, LocalDateTime createdAt) {
        jdbcTemplate.update("update interview_questions set created_at = ? where id = ?", createdAt, id);
    }
}
