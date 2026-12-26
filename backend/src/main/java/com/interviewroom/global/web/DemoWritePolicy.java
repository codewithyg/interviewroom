package com.interviewroom.global.web;

import com.interviewroom.global.exception.DemoWriteForbiddenException;
import com.interviewroom.material.controller.LearningMaterialController;
import com.interviewroom.material.controller.QuestionLearningMaterialController;
import com.interviewroom.question.controller.QuestionController;
import com.interviewroom.question.controller.QuestionReviewController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.NumberUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.util.WebUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class DemoWritePolicy implements HandlerInterceptor {

    private static final Set<String> WRITE_METHODS = Set.of("POST", "PATCH", "PUT", "DELETE");
    private static final String OWNERSHIP_PREFIX = DemoWritePolicy.class.getName() + ".";
    private final boolean enabled;

    public DemoWritePolicy(@Value("${interviewroom.demo.write-policy-enabled:false}") boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!enabled || !WRITE_METHODS.contains(request.getMethod()) || !(handler instanceof HandlerMethod method)) {
            return true;
        }

        Class<?> controller = method.getBeanType();
        if (controller == LearningMaterialController.class) {
            throw new DemoWriteForbiddenException();
        }
        if (controller == QuestionController.class && request.getMethod().equals("POST")) {
            return true;
        }
        if (controller == QuestionController.class || controller == QuestionReviewController.class
                || controller == QuestionLearningMaterialController.class) {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute(ownershipKey(questionId(request))) == null) {
                throw new DemoWriteForbiddenException();
            }
        }
        return true;
    }

    public Snapshot snapshot(HttpServletRequest request) {
        HttpSession session = enabled ? request.getSession(false) : null;
        if (session == null) {
            return new Snapshot(enabled, List.of());
        }

        synchronized (WebUtils.getSessionMutex(session)) {
            List<Long> ids = Collections.list(session.getAttributeNames()).stream()
                    .filter(name -> name.startsWith(OWNERSHIP_PREFIX))
                    .map(name -> Long.valueOf(name.substring(OWNERSHIP_PREFIX.length())))
                    .toList();
            return new Snapshot(enabled, ids);
        }
    }

    public record Snapshot(boolean enabled, List<Long> editableQuestionIds) {
    }

    private Long questionId(HttpServletRequest request) {
        var variables = (Map<?, ?>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (variables == null || !(variables.get("questionId") instanceof String id)) {
            throw new DemoWriteForbiddenException();
        }
        try {
            return NumberUtils.parseNumber(id, Long.class);
        } catch (NumberFormatException exception) {
            throw new DemoWriteForbiddenException();
        }
    }

    public void recordCreation(HttpServletRequest request, Long questionId) {
        if (enabled) {
            HttpSession session = request.getSession();
            synchronized (WebUtils.getSessionMutex(session)) {
                session.setAttribute(ownershipKey(questionId), true);
            }
        }
    }

    public void recordDeletion(HttpServletRequest request, Long questionId) {
        HttpSession session = enabled ? request.getSession(false) : null;
        if (session != null) {
            synchronized (WebUtils.getSessionMutex(session)) {
                session.removeAttribute(ownershipKey(questionId));
            }
        }
    }

    // 질문별 속성을 사용해 같은 세션의 동시 등록이 서로의 ID를 덮어쓰지 않게 한다.
    private String ownershipKey(Long questionId) {
        return OWNERSHIP_PREFIX + questionId;
    }
}
