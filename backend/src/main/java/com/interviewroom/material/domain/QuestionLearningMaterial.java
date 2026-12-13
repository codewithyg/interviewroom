package com.interviewroom.material.domain;

import com.interviewroom.question.domain.InterviewQuestion;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
        name = "question_learning_materials",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_question_learning_materials_question_material",
                columnNames = {"question_id", "material_id"}
        ),
        indexes = @Index(name = "idx_question_learning_materials_material_id", columnList = "material_id")
)
public class QuestionLearningMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_question_learning_materials_question"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private InterviewQuestion question;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_question_learning_materials_material"))
    private LearningMaterial material;

    protected QuestionLearningMaterial() {
    }

    public QuestionLearningMaterial(InterviewQuestion question, LearningMaterial material) {
        this.question = question;
        this.material = material;
    }
}
