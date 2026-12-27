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

    public enum Resource {
        // 기존 질문 세션 키를 유지하고 자료는 질문 키와 겹치지 않는 접두사를 사용한다.
        QUESTION("questionId", ".", "질문"),
        LEARNING_MATERIAL("materialId", ":material:", "학습 자료");

        private final String pathVariable;
        private final String prefix;
        private final String displayName;

        Resource(String pathVariable, String separator, String displayName) {
            this.pathVariable = pathVariable;
            this.prefix = DemoWritePolicy.class.getName() + separator;
            this.displayName = displayName;
        }

        private String ownershipKey(Long id) {
            return prefix + id;
        }

        private List<Long> ownedIds(List<String> names) {
            return names.stream()
                    .filter(name -> name.startsWith(prefix))
                    .map(name -> Long.valueOf(name.substring(prefix.length())))
                    .toList();
        }
    }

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
        if ((controller == QuestionController.class || controller == LearningMaterialController.class)
                && request.getMethod().equals("POST")) {
            return true;
        }
        if (controller == LearningMaterialController.class) {
            requireOwnership(request, Resource.LEARNING_MATERIAL);
        } else if (controller == QuestionController.class || controller == QuestionReviewController.class
                || controller == QuestionLearningMaterialController.class) {
            requireOwnership(request, Resource.QUESTION);
        }
        return true;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Snapshot snapshot(HttpServletRequest request) {
        HttpSession session = enabled ? request.getSession(false) : null;
        if (session == null) {
            return new Snapshot(enabled, List.of(), List.of());
        }

        synchronized (WebUtils.getSessionMutex(session)) {
            List<String> names = Collections.list(session.getAttributeNames());
            return new Snapshot(enabled, Resource.QUESTION.ownedIds(names), Resource.LEARNING_MATERIAL.ownedIds(names));
        }
    }

    public record Snapshot(boolean enabled, List<Long> editableQuestionIds, List<Long> editableLearningMaterialIds) {
    }

    private void requireOwnership(HttpServletRequest request, Resource resource) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(resource.ownershipKey(resourceId(request, resource))) == null) {
            throw new DemoWriteForbiddenException(resource.displayName);
        }
    }

    private Long resourceId(HttpServletRequest request, Resource resource) {
        var variables = (Map<?, ?>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (variables == null || !(variables.get(resource.pathVariable) instanceof String id)) {
            throw new DemoWriteForbiddenException(resource.displayName);
        }
        try {
            return NumberUtils.parseNumber(id, Long.class);
        } catch (NumberFormatException exception) {
            throw new DemoWriteForbiddenException(resource.displayName);
        }
    }

    public void recordCreation(HttpServletRequest request, Resource resource, Long id) {
        if (enabled) {
            HttpSession session = request.getSession();
            synchronized (WebUtils.getSessionMutex(session)) {
                session.setAttribute(resource.ownershipKey(id), true);
            }
        }
    }

    public void recordDeletion(HttpServletRequest request, Resource resource, Long id) {
        HttpSession session = enabled ? request.getSession(false) : null;
        if (session != null) {
            synchronized (WebUtils.getSessionMutex(session)) {
                session.removeAttribute(resource.ownershipKey(id));
            }
        }
    }
}
