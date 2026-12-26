package com.interviewroom.material.controller;

import com.interviewroom.material.domain.LearningMaterial;
import com.interviewroom.material.domain.LearningMaterialType;
import com.interviewroom.material.repository.LearningMaterialRepository;
import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.domain.QuestionType;
import com.interviewroom.question.repository.InterviewQuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:learning-material-api")
@ActiveProfiles("test")
@AutoConfigureMockMvc
class LearningMaterialApiTest {

    private static final String MATERIALS = "/api/v1/learning-materials";
    private static final String MATERIALS_PAGE = MATERIALS + "/page";
    private static final String QUESTION = "/api/v1/questions/{questionId}";
    private static final String LINKS = QUESTION + "/learning-materials";
    private static final String LINK = LINKS + "/{materialId}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InterviewQuestionRepository questionRepository;

    @Autowired
    private LearningMaterialRepository materialRepository;

    @BeforeEach
    void clearQuestionsAndMaterials() {
        questionRepository.deleteAll();
        materialRepository.deleteAll();
    }

    @Test
    @DisplayName("URL 없이 자료를 등록하고 목록 조회, 수정, 상세 조회, 삭제를 할 수 있다.")
    void createsUpdatesAndDeletesMaterial() throws Exception {
        var response = create("""
                {"title":"이펙티브 자바","type":"BOOK","note":"아이템 17, 100쪽"}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("이펙티브 자바"))
                .andExpect(jsonPath("$.type").value("BOOK"))
                .andExpect(jsonPath("$.url").hasJsonPath())
                .andExpect(jsonPath("$.url").isEmpty())
                .andExpect(jsonPath("$.createdAt").isString())
                .andExpect(jsonPath("$.updatedAt").isString())
                .andReturn().getResponse();
        var created = objectMapper.readTree(response.getContentAsString());
        long id = created.get("id").longValue();

        mockMvc.perform(get(MATERIALS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id));

        var updatedResponse = mockMvc.perform(patch(MATERIALS + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"불변 객체 강의","type":"LECTURE","url":"https://example.com/lecture","note":"12:34"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("불변 객체 강의"))
                .andExpect(jsonPath("$.type").value("LECTURE"))
                .andExpect(jsonPath("$.url").value("https://example.com/lecture"))
                .andExpect(jsonPath("$.note").value("12:34"))
                .andExpect(jsonPath("$.createdAt").value(created.get("createdAt").stringValue()))
                .andReturn().getResponse();
        var updated = objectMapper.readTree(updatedResponse.getContentAsString());
        assertThat(updated.get("updatedAt")).isNotEqualTo(created.get("updatedAt"));

        mockMvc.perform(get(MATERIALS + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updatedAt").value(updated.get("updatedAt").stringValue()));

        mockMvc.perform(delete(MATERIALS + "/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get(MATERIALS + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("존재하지 않는 학습 자료입니다."))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    @DisplayName("페이지 파라미터를 생략하면 첫 페이지의 학습 자료 10개를 반환한다.")
    void returnsFirstPageByDefault() throws Exception {
        saveMaterial();
        long firstPageLastId = saveMaterial();
        for (int i = 0; i < 8; i++) {
            saveMaterial();
        }
        long latestId = saveMaterial();

        mockMvc.perform(get(MATERIALS_PAGE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(10))
                .andExpect(jsonPath("$.items[0].id").value(latestId))
                .andExpect(jsonPath("$.items[0].title").value("스프링 가이드"))
                .andExpect(jsonPath("$.items[0].type").value("DOCUMENT"))
                .andExpect(jsonPath("$.items[0].url").hasJsonPath())
                .andExpect(jsonPath("$.items[0].note").hasJsonPath())
                .andExpect(jsonPath("$.items[0].createdAt").isString())
                .andExpect(jsonPath("$.items[0].updatedAt").isString())
                .andExpect(jsonPath("$.items[9].id").value(firstPageLastId))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(11))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @DisplayName("여러 페이지의 자료를 ID 내림차순으로 조회하고 전체 건수와 페이지 수를 유지한다.")
    void returnsMaterialsInDescendingIdOrderAcrossPages() throws Exception {
        long firstId = saveMaterial();
        long secondId = saveMaterial();
        long thirdId = saveMaterial();
        long fourthId = saveMaterial();
        long fifthId = saveMaterial();

        mockMvc.perform(get(MATERIALS_PAGE).param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].id").value(fifthId))
                .andExpect(jsonPath("$.items[1].id").value(fourthId))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));

        mockMvc.perform(get(MATERIALS_PAGE).param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].id").value(thirdId))
                .andExpect(jsonPath("$.items[1].id").value(secondId))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));

        mockMvc.perform(get(MATERIALS_PAGE).param("page", "2").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value(firstId))
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));

        mockMvc.perform(get(MATERIALS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].id").value(fifthId))
                .andExpect(jsonPath("$[1].id").value(fourthId))
                .andExpect(jsonPath("$[2].id").value(thirdId))
                .andExpect(jsonPath("$[3].id").value(secondId))
                .andExpect(jsonPath("$[4].id").value(firstId));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100})
    @DisplayName("학습 자료가 없으면 빈 목록과 전체 건수 및 페이지 수 0을 반환한다.")
    void returnsEmptyPageWhenNoMaterials(int size) throws Exception {
        mockMvc.perform(get(MATERIALS_PAGE).param("size", String.valueOf(size)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(size))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    @ParameterizedTest
    @CsvSource({"2, 2, 2", "2147483647, 1, 3"})
    @DisplayName("마지막 페이지를 넘어가면 빈 목록과 실제 전체 건수 및 페이지 수를 반환한다.")
    void returnsEmptyPageBeyondLastPage(int page, int size, int totalPages) throws Exception {
        for (int i = 0; i < 3; i++) {
            saveMaterial();
        }

        mockMvc.perform(get(MATERIALS_PAGE)
                        .param("page", String.valueOf(page))
                        .param("size", String.valueOf(size)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.page").value(page))
                .andExpect(jsonPath("$.size").value(size))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(totalPages));
    }

    @ParameterizedTest
    @CsvSource({"-1, 10", "0, -1", "0, 0", "0, 101", "2147483647, 2"})
    @DisplayName("페이지 번호나 크기가 허용 범위를 벗어나면 400을 반환한다.")
    void rejectsInvalidPagination(String page, String size) throws Exception {
        mockMvc.perform(get(MATERIALS_PAGE).param("page", page).param("size", size))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("페이지 번호 또는 페이지 크기가 허용 범위를 벗어났습니다."))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"page, unknown", "size, unknown", "page, 1.5", "size, 1.5", "page, 2147483648", "size, 2147483648"})
    @DisplayName("정수로 변환할 수 없는 페이지 파라미터는 필드 오류를 반환한다.")
    void rejectsInvalidNumericPageParameters(String field, String value) throws Exception {
        mockMvc.perform(get(MATERIALS_PAGE).param(field, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("잘못된 요청입니다."))
                .andExpect(jsonPath("$.errors[0].field").value(field))
                .andExpect(jsonPath("$.errors[0].message").value("올바른 형식으로 입력해주세요."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "파일.pdf", "ftp://example.com/file", "https:///file", "https://example.com//bad path"})
    @DisplayName("유효하지 않은 URL을 입력하면 url 필드 오류를 반환한다.")
    void rejectsInvalidUrl(String url) throws Exception {
        create("""
                {"title":"운영체제","type":"DOCUMENT","url":"%s"}
                """.formatted(url))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("잘못된 요청입니다."))
                .andExpect(jsonPath("$.errors[0].field").value("url"))
                .andExpect(jsonPath("$.errors[0].message").value("자료 URL은 유효한 http 또는 https URL이어야 합니다."));
    }

    @Test
    @DisplayName("필수 필드 누락과 지원하지 않는 자료 유형을 거부한다.")
    void rejectsMissingFieldsAndUnknownType() throws Exception {
        create("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(2));
        create("""
                {"title":"운영체제","type":"PDF"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("잘못된 요청입니다."))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    @DisplayName("연결 해제와 질문 삭제는 해당 질문의 연결만 제거하고 자료의 수정 시각을 유지한다.")
    void preservesSharedMaterialsAndAuditTime() throws Exception {
        long firstQuestionId = saveQuestion();
        long secondQuestionId = saveQuestion();
        long materialId = saveMaterial();
        var updatedAt = materialRepository.findById(materialId).orElseThrow().getUpdatedAt();

        mockMvc.perform(put(LINK, firstQuestionId, materialId)).andExpect(status().isNoContent());
        mockMvc.perform(put(LINK, secondQuestionId, materialId)).andExpect(status().isNoContent());
        assertThat(materialRepository.findById(materialId).orElseThrow().getUpdatedAt()).isEqualTo(updatedAt);

        mockMvc.perform(delete(MATERIALS + "/{id}", materialId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("질문에 연결된 학습 자료입니다. 연결을 먼저 해제해주세요."))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(delete(LINK, firstQuestionId, materialId)).andExpect(status().isNoContent());
        mockMvc.perform(delete(LINK, firstQuestionId, materialId)).andExpect(status().isNoContent());
        mockMvc.perform(get(LINKS, firstQuestionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get(LINKS, secondQuestionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(materialId));
        assertThat(materialRepository.findById(materialId).orElseThrow().getUpdatedAt()).isEqualTo(updatedAt);

        mockMvc.perform(put(LINK, firstQuestionId, materialId)).andExpect(status().isNoContent());
        mockMvc.perform(delete(QUESTION, secondQuestionId)).andExpect(status().isNoContent());
        mockMvc.perform(get(LINKS, firstQuestionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(materialId));
        mockMvc.perform(get(LINKS, secondQuestionId)).andExpect(status().isNotFound());
        mockMvc.perform(delete(MATERIALS + "/{id}", materialId)).andExpect(status().isConflict());

        mockMvc.perform(delete(QUESTION, firstQuestionId)).andExpect(status().isNoContent());
        mockMvc.perform(get(MATERIALS + "/{id}", materialId)).andExpect(status().isOk());
        mockMvc.perform(delete(MATERIALS + "/{id}", materialId)).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("다섯 자리를 모두 채워도 중복 연결은 성공하고 새 연결은 거부한다.")
    void allowsDuplicateAtLimitAndRejectsNewLink() throws Exception {
        long questionId = saveQuestion();
        long firstMaterialId = saveMaterial();
        mockMvc.perform(put(LINK, questionId, firstMaterialId)).andExpect(status().isNoContent());
        for (int i = 0; i < 4; i++) {
            mockMvc.perform(put(LINK, questionId, saveMaterial())).andExpect(status().isNoContent());
        }

        mockMvc.perform(put(LINK, questionId, firstMaterialId)).andExpect(status().isNoContent());
        mockMvc.perform(put(LINK, questionId, saveMaterial()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("질문에는 학습 자료를 최대 5개까지 연결할 수 있습니다."));
        mockMvc.perform(get(LINKS, questionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    @DisplayName("연결 한 자리가 남았을 때 동시 요청 중 하나만 성공한다.")
    void permitsOnlyOneConcurrentLinkForTheLastSlot() throws Exception {
        long questionId = saveQuestion();
        for (int i = 0; i < 4; i++) {
            mockMvc.perform(put(LINK, questionId, saveMaterial())).andExpect(status().isNoContent());
        }

        long firstMaterialId = saveMaterial();
        long secondMaterialId = saveMaterial();
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> linkConcurrently(questionId, firstMaterialId, ready, start));
            var second = executor.submit(() -> linkConcurrently(questionId, secondMaterialId, ready, start));
            boolean bothReady = ready.await(5, TimeUnit.SECONDS);
            start.countDown();
            assertThat(bothReady).isTrue();
            assertThat(new Integer[]{first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(204, 409);
        }

        mockMvc.perform(get(LINKS, questionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    @DisplayName("연결 요청의 질문이나 자료가 없으면 기존 오류 형식으로 404를 반환한다.")
    void returnsNotFoundForMissingQuestionOrMaterial() throws Exception {
        long materialId = saveMaterial();
        long questionId = saveQuestion();

        mockMvc.perform(put(LINK, Long.MAX_VALUE, materialId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("존재하지 않는 면접 질문입니다."));
        mockMvc.perform(put(LINK, questionId, Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("존재하지 않는 학습 자료입니다."));
        mockMvc.perform(delete(LINK, questionId, Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    private int linkConcurrently(long questionId, long materialId, CountDownLatch ready, CountDownLatch start)
            throws Exception {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("동시 요청을 시작하지 못했습니다.");
        }
        return mockMvc.perform(put(LINK, questionId, materialId)).andReturn().getResponse().getStatus();
    }

    private ResultActions create(String body) throws Exception {
        return mockMvc.perform(post(MATERIALS).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private long saveQuestion() {
        return questionRepository.save(new InterviewQuestion(
                "스프링 빈의 기본 스코프는 무엇인가요?", "싱글턴입니다.",
                Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED
        )).getId();
    }

    private long saveMaterial() {
        return materialRepository.save(new LearningMaterial(
                "스프링 가이드", LearningMaterialType.DOCUMENT, null, null
        )).getId();
    }
}
