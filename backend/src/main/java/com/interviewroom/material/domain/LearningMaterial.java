package com.interviewroom.material.domain;

import com.interviewroom.global.common.BaseTimeEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "learning_materials")
public class LearningMaterial extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private LearningMaterialType type;

    @Column(length = 2048)
    private String url;

    @Column(length = 500)
    private String note;

    protected LearningMaterial() {
    }

    public LearningMaterial(String title, LearningMaterialType type, String url, String note) {
        update(title, type, url, note);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LearningMaterialType getType() {
        return type;
    }

    public String getUrl() {
        return url;
    }

    public String getNote() {
        return note;
    }

    public void update(String title, LearningMaterialType type, String url, String note) {
        this.title = title;
        this.type = type;
        this.url = url;
        this.note = note;
    }
}
