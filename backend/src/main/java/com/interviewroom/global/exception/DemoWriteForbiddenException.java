package com.interviewroom.global.exception;

public class DemoWriteForbiddenException extends RuntimeException {

    public DemoWriteForbiddenException() {
        super("데모에서는 현재 세션에서 등록한 질문만 변경할 수 있습니다.");
    }
}
