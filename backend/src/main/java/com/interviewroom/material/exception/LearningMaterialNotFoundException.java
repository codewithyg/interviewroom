package com.interviewroom.material.exception;

public class LearningMaterialNotFoundException extends RuntimeException {

    public LearningMaterialNotFoundException() {
        super("존재하지 않는 학습 자료입니다.");
    }
}
