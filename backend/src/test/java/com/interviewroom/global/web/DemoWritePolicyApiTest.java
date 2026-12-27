package com.interviewroom.global.web;

import com.interviewroom.material.domain.LearningMaterial;
import com.interviewroom.material.domain.LearningMaterialType;
import com.interviewroom.material.dto.LearningMaterialResponse;
import com.interviewroom.material.repository.LearningMaterialRepository;
import com.interviewroom.material.repository.QuestionLearningMaterialRepository;
import com.interviewroom.material.service.QuestionLearningMaterialService;
import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.domain.QuestionType;
import com.interviewroom.question.repository.InterviewQuestionRepository;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.arrayContainingInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "interviewroom.demo.write-policy-enabled=true")
@ActiveProfiles("test")
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
class DemoWritePolicyApiTest {

    private static final String WRITE_POLICY = "/api/v1/demo/write-policy";
    private static final String QUESTIONS = "/api/v1/questions";
    private static final String QUESTION = QUESTIONS + "/{questionId}";
    private static final String LINKS = QUESTION + "/learning-materials";
    private static final String LINK = LINKS + "/{materialId}";
    private static final String MATERIALS = "/api/v1/learning-materials";
    private static final String MATERIAL = MATERIALS + "/{materialId}";
    private static final String CREATE_MATERIAL = """
            {"title":"새 자료","type":"BOOK"}
            """;
    private static final String CREATE = """
            {"question":"새 질문","answer":"답변","category":"SPRING","difficulty":"NORMAL","questionType":"EXPECTED"}
            """;
    private static final String UPDATE = """
            {"question":"수정한 질문","answer":"수정한 답변","category":"JAVA","difficulty":"HARD","questionType":"ACTUAL"}
            """;
    private static final String FAVORITE = """
            {"favorite":true}
            """;
    private static final String REVIEW = """
            {"reviewStatus":"REVIEWED"}
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private InterviewQuestionRepository questions;
    @Autowired
    private LearningMaterialRepository materials;
    @Autowired
    private QuestionLearningMaterialService links;
    @Autowired
    private QuestionLearningMaterialRepository linkRepository;
    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void clearData() {
        questions.deleteAll();
        materials.deleteAll();
    }

    @Test
    @DisplayName("세션 없이 정책을 조회하면 세션을 만들지 않고 빈 목록을 반환한다.")
    void readsPolicyWithoutStartingSession() throws Exception {
        assertPolicy(null, List.of());
        assertPolicy(new MockHttpSession(), List.of());
    }

    @Test
    @DisplayName("샘플 질문과 다른 세션의 질문을 제외하고 삭제한 질문만 목록에서 제거한다.")
    void listsOnlyCurrentSessionQuestionsAndReflectsDeletion() throws Exception {
        questions.save(new InterviewQuestion(
                "샘플 질문", "샘플 답변", Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED
        ));
        var first = createQuestion(null);
        var second = createQuestion(first.session());
        var other = createQuestion(null);

        assertPolicy(first.session(), List.of(first.id(), second.id()));
        assertPolicy(other.session(), List.of(other.id()));
        assertPolicy(null, List.of());

        mockMvc.perform(delete(QUESTION, first.id()).session(first.session()))
                .andExpect(status().isNoContent());
        assertPolicy(first.session(), List.of(second.id()));
    }

    @Test
    @DisplayName("등록 응답의 세션과 ID로 수정·삭제하고 삭제 후에는 권한을 잃는다.")
    void allowsOwnerCrudAndForgetsDeletedId() throws Exception {
        var created = createQuestion(null);
        long id = created.id();
        assertThat(questions.findById(id).orElseThrow().getQuestion()).isEqualTo("새 질문");

        mockMvc.perform(update(id).session(created.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.question").value("수정한 질문"));
        assertThat(questions.findById(id).orElseThrow().getAnswer()).isEqualTo("수정한 답변");

        mockMvc.perform(delete(QUESTION, id).session(created.session())).andExpect(status().isNoContent());
        assertThat(questions.findById(id)).isEmpty();
        forbidden(delete(QUESTION, id).session(created.session()));
    }

    @Test
    @DisplayName("다른 세션과 세션 없는 요청은 질문을 수정하거나 삭제할 수 없다.")
    void rejectsOtherSessionAndAnonymousWrites() throws Exception {
        long id = createQuestion(null).id();
        var other = createQuestion(null).session();
        forbidden(update(id).session(other));
        forbidden(delete(QUESTION, id).session(other));
        assertThat(forbidden(update(id))).isNull();
        assertThat(forbidden(delete(QUESTION, id))).isNull();
        assertThat(questions.findById(id).orElseThrow().getQuestion()).isEqualTo("새 질문");
    }

    @Test
    @DisplayName("등록 검증 실패 시 세션을 생성하지 않는다.")
    void failedCreationDoesNotStartSession() throws Exception {
        var result = mockMvc.perform(post(QUESTIONS).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andReturn();
        assertThat(result.getRequest().getSession(false)).isNull();
        assertThat(questions.count()).isZero();
    }

    @Test
    @DisplayName("미리 적재한 질문과 연결 자료는 공개 조회만 허용한다.")
    void protectsPreloadedQuestionFromSessionWithOwnQuestion() throws Exception {
        long id = questions.save(new InterviewQuestion(
                "샘플 질문", "샘플 답변", Category.SPRING, Difficulty.NORMAL, QuestionType.EXPECTED
        )).getId();
        long material = saveMaterial();
        links.linkMaterial(id, material);
        var session = createQuestion(null).session();

        mockMvc.perform(get(QUESTIONS)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get(QUESTIONS + "/page")).andExpect(status().isOk());
        mockMvc.perform(get(QUESTIONS + "/summary")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(2));
        mockMvc.perform(get(QUESTION, id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));

        forbidden(update(id).session(session));
        forbidden(delete(QUESTION, id).session(session));
        forbidden(favorite(id).session(session));
        forbidden(review(id).session(session));
        forbidden(put(LINK, id, saveMaterial()).session(session));
        forbidden(delete(LINK, id, material).session(session));

        mockMvc.perform(get(QUESTION, id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.question").value("샘플 질문"))
                .andExpect(jsonPath("$.answer").value("샘플 답변"))
                .andExpect(jsonPath("$.favorite").value(false))
                .andExpect(jsonPath("$.reviewStatus").value("NOT_REVIEWED"));
        mockMvc.perform(get(LINKS, id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(material));
    }

    @Test
    @DisplayName("등록 세션만 즐겨찾기, 복습 상태와 학습 자료 연결을 변경할 수 있다.")
    void restrictsReviewAndLinksToOwner() throws Exception {
        var owner = createQuestion(null);
        long id = owner.id();
        long material = saveMaterial();
        var other = new MockHttpSession();
        forbidden(favorite(id).session(other));
        forbidden(review(id).session(other));
        forbidden(put(LINK, id, material).session(other));

        mockMvc.perform(favorite(id).session(owner.session())).andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(true));
        mockMvc.perform(review(id).session(owner.session())).andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewStatus").value("REVIEWED"));
        mockMvc.perform(put(LINK, id, material).session(owner.session())).andExpect(status().isNoContent());
        forbidden(delete(LINK, id, material).session(other));
        mockMvc.perform(get(LINKS, id)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(material));
        mockMvc.perform(delete(LINK, id, material).session(owner.session())).andExpect(status().isNoContent());
        mockMvc.perform(get(LINKS, id)).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("본인 질문에서도 중복 연결, 5개 제한과 없는 자료의 오류 계약을 유지한다.")
    void preservesLinkRules() throws Exception {
        var owner = createQuestion(null);
        long id = owner.id();
        var session = owner.session();
        mockMvc.perform(put(LINK, id, Long.MAX_VALUE).session(session))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        mockMvc.perform(delete(LINK, id, Long.MAX_VALUE).session(session)).andExpect(status().isNotFound());

        long first = saveMaterial();
        mockMvc.perform(put(LINK, id, first).session(session)).andExpect(status().isNoContent());
        for (int i = 0; i < 4; i++) {
            mockMvc.perform(put(LINK, id, saveMaterial()).session(session)).andExpect(status().isNoContent());
        }
        mockMvc.perform(put(LINK, id, first).session(session)).andExpect(status().isNoContent());
        mockMvc.perform(put(LINK, id, saveMaterial()).session(session))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        mockMvc.perform(get(LINKS, id)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    @DisplayName("샘플 자료는 공개 조회할 수 있지만 같은 ID의 질문을 등록한 세션도 변경할 수 없다.")
    void protectsSampleMaterialWithSameIdAsOwnedQuestion() throws Exception {
        var question = createQuestion(null);
        long id = question.id();
        var session = question.session();
        jdbc.update("insert into learning_materials (id, title, type) values (?, ?, ?)", id, "스프링 가이드", "DOCUMENT");
        assertPolicy(session, List.of(id));
        forbidden(updateMaterial(id).session(session));
        forbidden(delete(MATERIAL, id).session(session));

        mockMvc.perform(get(MATERIALS)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(id));
        mockMvc.perform(get(MATERIALS + "/page")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(id));
        mockMvc.perform(get(MATERIAL, id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("스프링 가이드"));
    }

    @Test
    @DisplayName("자료 등록 세션에서 수정하고 삭제하면 해당 자료 권한만 사라진다.")
    void allowsMaterialOwnerCrudAndReflectsDeletion() throws Exception {
        var first = createMaterial(null);
        var session = first.session();
        assertPolicy(session, List.of(), first.id());
        var second = createMaterial(session);
        assertPolicy(session, List.of(), first.id(), second.id());

        mockMvc.perform(updateMaterial(first.id()).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("수정한 자료"));
        mockMvc.perform(delete(MATERIAL, first.id()).session(session)).andExpect(status().isNoContent());
        assertPolicy(session, List.of(), second.id());
        assertThat(materials.existsById(first.id())).isFalse();
        forbidden(delete(MATERIAL, first.id()).session(session));
    }

    @Test
    @DisplayName("자료 등록 검증에 실패하면 세션을 만들지 않는다.")
    void invalidMaterialDoesNotStartSession() throws Exception {
        var result = mockMvc.perform(post(MATERIALS).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andReturn();
        assertThat(result.getRequest().getSession(false)).isNull();
        assertThat(materials.count()).isZero();
    }

    @Test
    @DisplayName("다른 세션과 무세션 요청은 자료를 수정하거나 삭제할 수 없다.")
    void isolatesMaterialOwnershipBySession() throws Exception {
        var first = createMaterial(null);
        var other = createMaterial(null);
        assertPolicy(first.session(), List.of(), first.id());
        assertPolicy(other.session(), List.of(), other.id());
        forbidden(updateMaterial(first.id()).session(other.session()));
        forbidden(delete(MATERIAL, first.id()).session(other.session()));
        assertThat(forbidden(updateMaterial(first.id()))).isNull();
        assertThat(forbidden(delete(MATERIAL, first.id()))).isNull();
        assertThat(materials.findById(first.id()).orElseThrow().getTitle()).isEqualTo("새 자료");
    }

    @Test
    @DisplayName("다른 세션의 질문에 연결된 자료는 등록 세션에도 409를 반환하고 연결과 권한을 유지한다.")
    void rejectsDeletionOfMaterialLinkedByAnotherSession() throws Exception {
        var question = createQuestion(null);
        var material = createMaterial(null);
        forbidden(put(LINK, question.id(), material.id()).session(material.session()));
        mockMvc.perform(put(LINK, question.id(), material.id()).session(question.session()))
                .andExpect(status().isNoContent());
        forbidden(delete(LINK, question.id(), material.id()).session(material.session()));

        assertDeleteConflict(material);

        assertThat(materials.existsById(material.id())).isTrue();
        assertThat(links.getMaterials(question.id())).extracting(LearningMaterialResponse::id)
                .containsExactly(material.id());
        assertPolicy(material.session(), List.of(), material.id());
    }

    @Test
    @DisplayName("연결된 자료와 샘플 자료의 삭제 권한을 연결 여부보다 먼저 검사한다.")
    void checksOwnershipBeforeMaterialConflict() throws Exception {
        var question = createQuestion(null);
        var material = createMaterial(null);
        long sample = saveMaterial();
        links.linkMaterial(question.id(), material.id());
        links.linkMaterial(question.id(), sample);

        forbidden(delete(MATERIAL, material.id()).session(question.session()));
        assertThat(forbidden(delete(MATERIAL, material.id()))).isNull();
        forbidden(delete(MATERIAL, sample).session(material.session()));

        assertThat(materials.existsById(material.id())).isTrue();
        assertThat(materials.existsById(sample)).isTrue();
        assertThat(links.getMaterials(question.id())).extracting(LearningMaterialResponse::id)
                .containsExactly(material.id(), sample);
        assertPolicy(question.session(), List.of(question.id()));
        assertPolicy(material.session(), List.of(), material.id());
    }

    @Test
    @DisplayName("각 질문의 등록 세션이 마지막 연결까지 해제해야 자료를 삭제하고 권한을 제거한다.")
    void deletesMaterialOnlyAfterLastLinkIsRemoved() throws Exception {
        var material = createMaterial(null);
        var first = createQuestion(null);
        var second = createQuestion(material.session());
        mockMvc.perform(put(LINK, first.id(), material.id()).session(first.session()))
                .andExpect(status().isNoContent());
        mockMvc.perform(put(LINK, second.id(), material.id()).session(second.session()))
                .andExpect(status().isNoContent());

        assertDeleteConflict(material);
        assertThat(links.getMaterials(first.id())).extracting(LearningMaterialResponse::id)
                .containsExactly(material.id());
        assertThat(links.getMaterials(second.id())).extracting(LearningMaterialResponse::id)
                .containsExactly(material.id());

        mockMvc.perform(delete(LINK, first.id(), material.id()).session(first.session()))
                .andExpect(status().isNoContent());
        assertDeleteConflict(material);
        assertThat(links.getMaterials(first.id())).isEmpty();
        assertThat(links.getMaterials(second.id())).extracting(LearningMaterialResponse::id)
                .containsExactly(material.id());
        assertPolicy(material.session(), List.of(second.id()), material.id());

        mockMvc.perform(delete(LINK, second.id(), material.id()).session(second.session()))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete(MATERIAL, material.id()).session(material.session())).andExpect(status().isNoContent());
        mockMvc.perform(get(MATERIAL, material.id())).andExpect(status().isNotFound());
        assertPolicy(material.session(), List.of(second.id()));
    }

    @Test
    @DisplayName("질문을 삭제하면 연결만 제거하고 다른 세션의 학습 자료와 권한은 유지한다.")
    void deletingQuestionPreservesMaterialAndOwnership() throws Exception {
        var question = createQuestion(null);
        var material = createMaterial(null);
        links.linkMaterial(question.id(), material.id());

        mockMvc.perform(delete(QUESTION, question.id()).session(question.session())).andExpect(status().isNoContent());

        assertThat(questions.existsById(question.id())).isFalse();
        assertThat(linkRepository.countByQuestionId(question.id())).isZero();
        mockMvc.perform(get(MATERIAL, material.id())).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(material.id()));
        assertPolicy(question.session(), List.of());
        assertPolicy(material.session(), List.of(), material.id());
    }

    @Test
    @DisplayName("연결이 없는 자료 삭제가 커밋 시 실패하면 자료와 세션 권한을 유지한다.")
    void keepsOwnershipOnDeleteCommitFailure() throws Exception {
        var owner = createMaterial(null);
        jdbc.execute("create table delete_guard (material_id bigint references learning_materials(id))");
        try {
            jdbc.update("insert into delete_guard values (?)", owner.id());
            assertThatThrownBy(() -> mockMvc.perform(delete(MATERIAL, owner.id()).session(owner.session())))
                    .hasRootCauseInstanceOf(SQLIntegrityConstraintViolationException.class);
            assertThat(materials.existsById(owner.id())).isTrue();
            assertPolicy(owner.session(), List.of(), owner.id());
        } finally {
            jdbc.execute("drop table delete_guard");
        }
    }

    @Test
    @DisplayName("같은 세션에서 동시에 등록한 두 질문의 권한을 모두 유지한다.")
    void retainsBothConcurrentCreations() throws Exception {
        var session = new MockHttpSession();
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> createConcurrently(session, ready, start));
            var second = executor.submit(() -> createConcurrently(session, ready, start));
            boolean bothReady = ready.await(5, TimeUnit.SECONDS);
            start.countDown();
            assertThat(bothReady).isTrue();
            long firstId = first.get(10, TimeUnit.SECONDS);
            long secondId = second.get(10, TimeUnit.SECONDS);
            assertThat(firstId).isNotEqualTo(secondId);
            mockMvc.perform(delete(QUESTION, firstId).session(session)).andExpect(status().isNoContent());
            mockMvc.perform(delete(QUESTION, secondId).session(session)).andExpect(status().isNoContent());
        }
    }

    private void assertDeleteConflict(CreatedResource material) throws Exception {
        mockMvc.perform(delete(MATERIAL, material.id()).session(material.session()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("질문에 연결된 학습 자료입니다. 연결을 먼저 해제해주세요."))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    private void assertPolicy(MockHttpSession session, List<Long> questionIds, Long... materialIds) throws Exception {
        var request = get(WRITE_POLICY);
        if (session != null) {
            request.session(session);
        }
        var result = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.editableQuestionIds").isArray())
                .andExpect(jsonPath("$.editableQuestionIds").value(
                        arrayContainingInAnyOrder(questionIds.toArray(Long[]::new)), Long[].class))
                .andExpect(jsonPath("$.editableLearningMaterialIds").isArray())
                .andExpect(jsonPath("$.editableLearningMaterialIds").value(
                        arrayContainingInAnyOrder(materialIds), Long[].class))
                .andReturn();
        assertThat(result.getRequest().getSession(false)).isSameAs(session);
    }

    private long createConcurrently(MockHttpSession session, CountDownLatch ready, CountDownLatch start)
            throws Exception {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("동시 등록을 시작하지 못했습니다.");
        }
        return createQuestion(session).id();
    }

    private CreatedResource createQuestion(MockHttpSession session) throws Exception {
        return create(QUESTIONS, CREATE, session);
    }

    private CreatedResource createMaterial(MockHttpSession session) throws Exception {
        return create(MATERIALS, CREATE_MATERIAL, session);
    }

    private CreatedResource create(String path, String body, MockHttpSession session) throws Exception {
        var request = post(path).contentType(MediaType.APPLICATION_JSON).content(body);
        if (session != null) {
            request.session(session);
        }
        var result = mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();
        long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").longValue();
        var createdSession = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(createdSession).isNotNull();
        return new CreatedResource(id, createdSession);
    }

    private record CreatedResource(long id, MockHttpSession session) {
    }

    private MockHttpServletRequestBuilder updateMaterial(long id) {
        return patch(MATERIAL, id).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"수정한 자료","type":"BOOK"}
                """);
    }

    private MockHttpServletRequestBuilder update(long id) {
        return patch(QUESTION, id).contentType(MediaType.APPLICATION_JSON).content(UPDATE);
    }

    private MockHttpServletRequestBuilder favorite(long id) {
        return patch(QUESTION + "/favorite", id).contentType(MediaType.APPLICATION_JSON).content(FAVORITE);
    }

    private MockHttpServletRequestBuilder review(long id) {
        return patch(QUESTION + "/review-status", id).contentType(MediaType.APPLICATION_JSON).content(REVIEW);
    }

    private HttpSession forbidden(MockHttpServletRequestBuilder request) throws Exception {
        var result = mockMvc.perform(request)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.errors").isEmpty())
                .andReturn();
        return result.getRequest().getSession(false);
    }

    private long saveMaterial() {
        return materials.save(new LearningMaterial(
                "스프링 가이드", LearningMaterialType.DOCUMENT, null, null
        )).getId();
    }
}
