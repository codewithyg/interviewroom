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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:question-review-api")
@ActiveProfiles("test")
@AutoConfigureMockMvc
class QuestionReviewApiTest {

    private static final String QUESTIONS = "/api/v1/questions";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InterviewQuestionRepository repository;

    @BeforeEach
    void clearQuestions() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("새 질문에 기본값이 적용되고 즐겨찾기와 복습 상태를 각각 변경할 수 있다.")
    void createsQuestionsWithDefaultsAndChangesFavoriteIndependently() throws Exception {
        var created = mockMvc.perform(post(QUESTIONS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "question": "스프링에서 의존성 주입이란 무엇인가요?",
                                    "answer": "객체가 필요한 의존성을 직접 생성하는 대신 외부에서 전달받는 방식입니다.",
                                    "category": "SPRING",
                                    "difficulty": "NORMAL",
                                    "questionType": "EXPECTED"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.favorite").value(false))
                .andExpect(jsonPath("$.reviewStatus").value("NOT_REVIEWED"))
                .andExpect(jsonPath("$.lastReviewedAt").hasJsonPath())
                .andExpect(jsonPath("$.lastReviewedAt").isEmpty())
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").longValue();

        change(id, "favorite", """
                {"favorite": true}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(true))
                .andExpect(jsonPath("$.reviewStatus").value("NOT_REVIEWED"))
                .andExpect(jsonPath("$.lastReviewedAt").isEmpty());

        changeReviewStatus(id, "NEEDS_REVIEW")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(true))
                .andExpect(jsonPath("$.reviewStatus").value("NEEDS_REVIEW"))
                .andExpect(jsonPath("$.lastReviewedAt").isEmpty());

        mockMvc.perform(get(QUESTIONS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].favorite").value(true))
                .andExpect(jsonPath("$[0].reviewStatus").value("NEEDS_REVIEW"))
                .andExpect(jsonPath("$[0].lastReviewedAt").doesNotHaveJsonPath());

        change(id, "favorite", """
                {"favorite": false}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(false))
                .andExpect(jsonPath("$.reviewStatus").value("NEEDS_REVIEW"));

        mockMvc.perform(get(QUESTIONS + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(false))
                .andExpect(jsonPath("$.reviewStatus").value("NEEDS_REVIEW"))
                .andExpect(jsonPath("$.lastReviewedAt").isEmpty());
    }

    @Test
    @DisplayName("질문을 처음 복습 완료로 변경하면 서버 시각을 기록한다.")
    void recordsServerTimeWhenFirstReviewed() throws Exception {
        long id = repository.save(newQuestion()).getId();
        LocalDateTime before = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);

        var response = changeReviewStatus(id, "REVIEWED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewStatus").value("REVIEWED"))
                .andReturn();
        LocalDateTime reviewedAt = LocalDateTime.parse(
                objectMapper.readTree(response.getResponse().getContentAsString()).get("lastReviewedAt").stringValue()
        );

        assertThat(reviewedAt).isBetween(before, LocalDateTime.now());
        assertThat(repository.findById(id).orElseThrow().getLastReviewedAt()).isEqualTo(reviewedAt);
    }

    @Test
    @DisplayName("질문을 수정해도 즐겨찾기와 복습 상태가 유지되고 기존 API로 삭제할 수 있다.")
    void editingAndDeletingAReviewedQuestionUsesTheExistingCrudEndpoints() throws Exception {
        InterviewQuestion question = newQuestion();
        question.updateFavorite(true);
        question.updateReviewStatus(ReviewStatus.REVIEWED, LocalDateTime.of(2026, 1, 1, 12, 30));
        long id = repository.save(question).getId();

        mockMvc.perform(patch(QUESTIONS + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "question": "자바에서 제네릭의 타입 소거란 무엇인가요?",
                                    "answer": "컴파일러가 제네릭 타입 매개변수를 상한 타입으로 바꾸고 필요한 형변환을 삽입하는 과정입니다.",
                                    "category": "JAVA",
                                    "difficulty": "HARD",
                                    "questionType": "ACTUAL"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.question").value("자바에서 제네릭의 타입 소거란 무엇인가요?"))
                .andExpect(jsonPath("$.favorite").value(true))
                .andExpect(jsonPath("$.reviewStatus").value("REVIEWED"))
                .andExpect(jsonPath("$.lastReviewedAt").value("2026-01-01T12:30:00"));

        mockMvc.perform(delete(QUESTIONS + "/{id}", id)).andExpect(status().isNoContent());
        assertThat(repository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("다시 복습 완료로 전환할 때까지 마지막 복습 시각을 유지한다.")
    void keepsLastReviewedAtUntilTheNextTransitionToReviewed() throws Exception {
        LocalDateTime previousReview = LocalDateTime.of(2026, 1, 1, 12, 30);
        InterviewQuestion question = newQuestion();
        question.updateReviewStatus(ReviewStatus.REVIEWED, previousReview);
        long id = repository.save(question).getId();

        for (String reviewStatus : new String[]{"REVIEWED", "NEEDS_REVIEW", "NOT_REVIEWED"}) {
            changeReviewStatus(id, reviewStatus)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.reviewStatus").value(reviewStatus))
                    .andExpect(jsonPath("$.lastReviewedAt").value("2026-01-01T12:30:00"));
        }

        change(id, "favorite", """
                {"favorite": true}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastReviewedAt").value("2026-01-01T12:30:00"));

        changeReviewStatus(id, "REVIEWED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(true));
        assertThat(repository.findById(id).orElseThrow().getLastReviewedAt()).isAfter(previousReview);
    }

    @ParameterizedTest
    @CsvSource(value = {
            "favorite | {\"favorite\":true}",
            "review-status | {\"reviewStatus\":\"NEEDS_REVIEW\"}"
    }, delimiter = '|')
    @DisplayName("존재하지 않는 질문의 즐겨찾기나 복습 상태를 변경하면 404를 반환한다.")
    void returnsNotFoundForMissingQuestion(String path, String body) throws Exception {
        change(Long.MAX_VALUE, path, body)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("존재하지 않는 면접 질문입니다."))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @ParameterizedTest
    @CsvSource(value = {
            "favorite | {} | favorite",
            "favorite | {\"favorite\":null} | favorite",
            "review-status | {} | reviewStatus",
            "review-status | {\"reviewStatus\":null} | reviewStatus"
    }, delimiter = '|')
    @DisplayName("즐겨찾기 값이나 복습 상태가 누락되거나 null이면 400을 반환한다.")
    void rejectsMissingOrNullValues(String path, String body, String field) throws Exception {
        long id = repository.save(newQuestion()).getId();

        change(id, path, body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value(field));
    }

    @ParameterizedTest
    @CsvSource(value = {
            "favorite | {\"favorite\":\"true\"}",
            "favorite | {\"favorite\":1}",
            "favorite | {",
            "review-status | {\"reviewStatus\":\"UNKNOWN\"}",
            "review-status | {\"reviewStatus\":2}"
    }, delimiter = '|')
    @DisplayName("요청 본문의 형식이나 값이 잘못되면 400을 반환하고 질문 상태를 유지한다.")
    void rejectsMalformedOrUnsupportedValues(String path, String body) throws Exception {
        long id = repository.save(newQuestion()).getId();

        change(id, path, body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isEmpty());

        InterviewQuestion question = repository.findById(id).orElseThrow();
        assertThat(question.isFavorite()).isFalse();
        assertThat(question.getReviewStatus()).isEqualTo(ReviewStatus.NOT_REVIEWED);
    }

    @ParameterizedTest
    @CsvSource({"favorite, maybe", "reviewStatus, UNKNOWN"})
    @DisplayName("즐겨찾기나 복습 상태 검색 조건이 잘못되면 400을 반환한다.")
    void rejectsInvalidPageFilters(String field, String value) throws Exception {
        mockMvc.perform(get(QUESTIONS + "/page").param(field, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value(field));
    }

    @ParameterizedTest
    @CsvSource({"latest", "oldest"})
    @DisplayName("기존 검색 조건과 복습 관리 조건을 함께 적용해 정렬된 페이지 결과와 전체 건수를 반환한다.")
    void combinesV2AndV3FiltersForPageItemsAndTotals(String sort) throws Exception {
        InterviewQuestion older = new InterviewQuestion(
                "객체가 필요한 의존성을 외부에서 전달받는 방식은 무엇인가요?",
                "의존성 주입(DI)입니다. 예를 들어 생성자 인자로 필요한 객체를 전달할 수 있습니다.",
                Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED
        );
        InterviewQuestion newer = new InterviewQuestion(
                "스프링에서 DI를 적용하면 어떤 장점이 있나요?",
                "객체 간 결합도를 낮추고 테스트에서 실제 의존성을 대역으로 교체하기 쉬워집니다.",
                Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED
        );
        InterviewQuestion nonFavorite = newQuestion();
        nonFavorite.update(
                "스프링 컨테이너는 DI 과정에서 어떤 역할을 하나요?",
                "빈을 생성하고 각 빈에 필요한 의존성을 연결합니다.",
                Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED
        );
        saveForReview(nonFavorite, false, ReviewStatus.NEEDS_REVIEW);
        saveForReview(older, true, ReviewStatus.NEEDS_REVIEW);
        saveForReview(newer, true, ReviewStatus.NEEDS_REVIEW);
        saveForReview(new InterviewQuestion(
                "스프링에서 생성자 DI를 권장하는 이유는 무엇인가요?",
                "필수 의존성을 생성자 인자로 명시하고 주입받은 필드를 final로 선언할 수 있습니다.",
                Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED
        ), true, ReviewStatus.NOT_REVIEWED);
        saveForReview(newQuestion(), true, ReviewStatus.NEEDS_REVIEW);
        saveForReview(new InterviewQuestion(
                "프레임워크 없이 자바 코드에서 DI를 구현하려면 어떻게 해야 하나요?",
                "호출하는 쪽에서 필요한 객체를 생성하고 이를 사용하는 객체의 생성자에 전달합니다.",
                Category.JAVA, Difficulty.NORMAL, QuestionType.EXPECTED
        ), true, ReviewStatus.NEEDS_REVIEW);
        saveForReview(new InterviewQuestion(
                "생성자 DI를 사용할 때 두 빈이 서로를 참조하면 어떤 문제가 발생하나요?",
                "두 빈 모두 상대 빈이 먼저 생성되어야 하므로 컨테이너가 빈을 생성하지 못합니다.",
                Category.SPRING, Difficulty.HARD, QuestionType.EXPECTED
        ), true, ReviewStatus.NEEDS_REVIEW);
        saveForReview(new InterviewQuestion(
                "프로젝트에서 DI를 적용해 테스트하기 쉬워진 사례를 설명해 주세요.",
                "결제 서비스가 외부 결제 API 클라이언트를 주입받도록 바꾸고, 테스트에서는 대역으로 교체했습니다.",
                Category.SPRING, Difficulty.NORMAL, QuestionType.ACTUAL
        ), true, ReviewStatus.NEEDS_REVIEW);

        long firstId = sort.equals("oldest") ? older.getId() : newer.getId();
        long secondId = sort.equals("oldest") ? newer.getId() : older.getId();
        mockMvc.perform(v2PageRequest(sort).param("favorite", "true").param("reviewStatus", "NEEDS_REVIEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value(firstId))
                .andExpect(jsonPath("$.items[0].favorite").value(true))
                .andExpect(jsonPath("$.items[0].reviewStatus").value("NEEDS_REVIEW"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(v2PageRequest(sort)
                        .param("favorite", "true").param("reviewStatus", "NEEDS_REVIEW").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(secondId))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(v2PageRequest(sort).param("favorite", "false").param("reviewStatus", "NEEDS_REVIEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(nonFavorite.getId()))
                .andExpect(jsonPath("$.items[0].favorite").value(false))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(v2PageRequest(sort).param("favorite", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3));

        mockMvc.perform(v2PageRequest(sort).param("reviewStatus", "NEEDS_REVIEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    private MockHttpServletRequestBuilder v2PageRequest(String sort) {
        return get(QUESTIONS + "/page")
                .param("keyword", "DI")
                .param("category", "SPRING")
                .param("difficulty", "NORMAL")
                .param("questionType", "EXPECTED")
                .param("sort", sort)
                .param("size", "1");
    }

    private void saveForReview(InterviewQuestion question, boolean favorite, ReviewStatus status) {
        question.updateFavorite(favorite);
        question.updateReviewStatus(status, LocalDateTime.now());
        repository.save(question);
    }

    private ResultActions changeReviewStatus(long id, String reviewStatus) throws Exception {
        return change(id, "review-status", """
                {"reviewStatus": "%s"}
                """.formatted(reviewStatus));
    }

    private ResultActions change(long id, String path, String body) throws Exception {
        return mockMvc.perform(patch(QUESTIONS + "/{id}/" + path, id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private InterviewQuestion newQuestion() {
        return new InterviewQuestion(
                "스프링 빈의 기본 스코프는 무엇인가요?",
                "싱글턴입니다. 스프링 컨테이너는 빈 정의마다 하나의 인스턴스를 관리합니다.",
                Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED
        );
    }
}
