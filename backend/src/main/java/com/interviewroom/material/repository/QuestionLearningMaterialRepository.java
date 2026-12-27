package com.interviewroom.material.repository;

import com.interviewroom.material.domain.LearningMaterial;
import com.interviewroom.material.domain.QuestionLearningMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionLearningMaterialRepository extends JpaRepository<QuestionLearningMaterial, Long> {

    @Query("""
            select material from QuestionLearningMaterial link
            join link.material material
            where link.question.id = :questionId
            order by link.id
            """)
    List<LearningMaterial> findMaterialsByQuestionId(@Param("questionId") Long questionId);

    boolean existsByMaterialId(Long materialId);

    boolean existsByQuestionIdAndMaterialId(Long questionId, Long materialId);

    long countByQuestionId(Long questionId);

    @Modifying
    @Query("delete from QuestionLearningMaterial link where link.material.id = :materialId")
    void deleteLinksByMaterialId(@Param("materialId") Long materialId);

    @Modifying
    @Query("""
            delete from QuestionLearningMaterial link
            where link.question.id = :questionId and link.material.id = :materialId
            """)
    void deleteLink(@Param("questionId") Long questionId, @Param("materialId") Long materialId);
}
