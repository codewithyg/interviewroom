package com.interviewroom.material.service;

import com.interviewroom.material.domain.LearningMaterial;
import com.interviewroom.material.dto.LearningMaterialRequest;
import com.interviewroom.material.dto.LearningMaterialResponse;
import com.interviewroom.material.exception.LearningMaterialConflictException;
import com.interviewroom.material.exception.LearningMaterialNotFoundException;
import com.interviewroom.material.repository.LearningMaterialRepository;
import com.interviewroom.material.repository.QuestionLearningMaterialRepository;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LearningMaterialService {

    private final LearningMaterialRepository materialRepository;
    private final QuestionLearningMaterialRepository linkRepository;
    private final EntityManager entityManager;

    public LearningMaterialService(
            LearningMaterialRepository materialRepository,
            QuestionLearningMaterialRepository linkRepository,
            EntityManager entityManager
    ) {
        this.materialRepository = materialRepository;
        this.linkRepository = linkRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public LearningMaterialResponse createMaterial(LearningMaterialRequest request) {
        LearningMaterial material = new LearningMaterial(
                request.getTitle(), request.getType(), request.getUrl(), request.getNote()
        );
        materialRepository.saveAndFlush(material);
        return readPersistedMaterial(material);
    }

    @Transactional(readOnly = true)
    public List<LearningMaterialResponse> getMaterials() {
        return materialRepository.findAllByOrderByIdDesc()
                .stream()
                .map(LearningMaterialResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<LearningMaterialResponse> getMaterials(Pageable pageable) {
        return materialRepository.findAllByOrderByIdDesc(pageable)
                .map(LearningMaterialResponse::new);
    }

    @Transactional(readOnly = true)
    public LearningMaterialResponse getMaterial(Long materialId) {
        LearningMaterial material = materialRepository.findById(materialId)
                .orElseThrow(LearningMaterialNotFoundException::new);
        return new LearningMaterialResponse(material);
    }

    @Transactional
    public LearningMaterialResponse updateMaterial(Long materialId, LearningMaterialRequest request) {
        LearningMaterial material = findMaterialForUpdate(materialId);
        material.update(request.getTitle(), request.getType(), request.getUrl(), request.getNote());
        materialRepository.flush();
        return readPersistedMaterial(material);
    }

    @Transactional
    public void deleteMaterial(Long materialId, boolean unlinkFromQuestions) {
        LearningMaterial material = findMaterialForUpdate(materialId);
        if (unlinkFromQuestions) {
            linkRepository.deleteLinksByMaterialId(materialId);
        } else if (linkRepository.existsByMaterialId(materialId)) {
            throw new LearningMaterialConflictException("질문에 연결된 학습 자료입니다. 연결을 먼저 해제해주세요.");
        }
        materialRepository.delete(material);
    }

    private LearningMaterial findMaterialForUpdate(Long materialId) {
        return materialRepository.findForUpdateById(materialId)
                .orElseThrow(LearningMaterialNotFoundException::new);
    }

    private LearningMaterialResponse readPersistedMaterial(LearningMaterial material) {
        // 응답의 감사 시각을 DB에 저장된 정밀도와 일치시킨다.
        entityManager.refresh(material);
        return new LearningMaterialResponse(material);
    }
}
