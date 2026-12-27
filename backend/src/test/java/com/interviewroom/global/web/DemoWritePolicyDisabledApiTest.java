package com.interviewroom.global.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
class DemoWritePolicyDisabledApiTest {

    private static final String WRITE_POLICY = "/api/v1/demo/write-policy";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("기본 설정에서는 세션 유무와 관계없이 정책이 비활성이고 두 권한 목록이 비어 있다.")
    void returnsDisabledPolicyWithAndWithoutSession() throws Exception {
        assertDisabledPolicy(null);
        assertDisabledPolicy(new MockHttpSession());
    }

    private void assertDisabledPolicy(MockHttpSession session) throws Exception {
        var request = get(WRITE_POLICY);
        if (session != null) {
            request.session(session);
        }
        var result = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(jsonPath("$.enabled").value(false))
                .andExpect(jsonPath("$.editableQuestionIds").isArray())
                .andExpect(jsonPath("$.editableQuestionIds").isEmpty())
                .andExpect(jsonPath("$.editableLearningMaterialIds").isArray())
                .andExpect(jsonPath("$.editableLearningMaterialIds").isEmpty())
                .andReturn();
        assertThat(result.getRequest().getSession(false)).isSameAs(session);
    }
}
