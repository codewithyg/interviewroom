package com.interviewroom.material.exception;

public class InvalidLearningMaterialPageException extends RuntimeException {

    public InvalidLearningMaterialPageException() {
        super("페이지 번호 또는 페이지 크기가 허용 범위를 벗어났습니다.");
    }
}
