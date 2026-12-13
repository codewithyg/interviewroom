package com.interviewroom.material.service;

import com.interviewroom.material.domain.LearningMaterial;
import com.interviewroom.material.domain.QuestionLearningMaterial;
import com.interviewroom.material.dto.LearningMaterialResponse;
import com.interviewroom.material.exception.LearningMaterialConflictException;
import com.interviewroom.material.exception.LearningMaterialNotFoundException;
import com.interviewroom.material.repository.LearningMaterialRepository;
import com.interviewroom.material.repository.QuestionLearningMaterialRepository;
import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.exception.QuestionNotFoundException;
import com.interviewroom.question.repository.InterviewQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QuestionLearningMaterialService {

    private static final int MAX_MATERIALS_PER_QUESTION = 5;

    private final InterviewQuestionRepository questionRepository;
    private final LearningMaterialRepository materialRepository;
    private final QuestionLearningMaterialRepository linkRepository;

    public QuestionLearningMaterialService(
            InterviewQuestionRepository questionRepository,
            LearningMaterialRepository materialRepository,
            QuestionLearningMaterialRepository linkRepository
    ) {
        this.questionRepository = questionRepository;
        this.materialRepository = materialRepository;
        this.linkRepository = linkRepository;
    }

    @Transactional(readOnly = true)
    public List<LearningMaterialResponse> getMaterials(Long questionId) {
        if (!questionRepository.existsById(questionId)) {
            throw new QuestionNotFoundException();
        }
        return linkRepository.findMaterialsByQuestionId(questionId)
                .stream()
                .map(LearningMaterialResponse::new)
                .toList();
    }

    @Transactional
    public void linkMaterial(Long questionId, Long materialId) {
        InterviewQuestion question = lockQuestion(questionId);
        LearningMaterial material = lockMaterial(materialId);

        // 질문 잠금을 얻은 뒤 연결을 조회해 동시 요청 간 중복과 개수 초과를 방지한다.
        if (linkRepository.existsByQuestionIdAndMaterialId(questionId, materialId)) {
            return;
        }
        if (linkRepository.countByQuestionId(questionId) >= MAX_MATERIALS_PER_QUESTION) {
            throw new LearningMaterialConflictException("질문에는 학습 자료를 최대 5개까지 연결할 수 있습니다.");
        }
        linkRepository.save(new QuestionLearningMaterial(question, material));
    }

    @Transactional
    public void unlinkMaterial(Long questionId, Long materialId) {
        lockQuestion(questionId);
        lockMaterial(materialId);
        linkRepository.deleteLink(questionId, materialId);
    }

    private InterviewQuestion lockQuestion(Long questionId) {
        return questionRepository.findForUpdateById(questionId)
                .orElseThrow(QuestionNotFoundException::new);
    }

    private LearningMaterial lockMaterial(Long materialId) {
        return materialRepository.findForUpdateById(materialId)
                .orElseThrow(LearningMaterialNotFoundException::new);
    }
}
