package com.interviewroom.global.config;

public final class OpenApiExamples {

    public static final String QUESTION_VALIDATION = """
            {"status":400,"message":"잘못된 요청입니다.","errors":[
              {"field":"question","message":"질문 내용은 필수입니다."}
            ]}
            """;
    public static final String SEARCH_VALIDATION = """
            {"status":400,"message":"잘못된 요청입니다.","errors":[
              {"field":"sort","message":"\\"latest|oldest\\"와 일치해야 합니다"}
            ]}
            """;
    public static final String MATERIAL_VALIDATION = """
            {"status":400,"message":"잘못된 요청입니다.","errors":[
              {"field":"url","message":"자료 URL은 유효한 http 또는 https URL이어야 합니다."}
            ]}
            """;
    public static final String UNREADABLE_REQUEST = """
            {"status":400,"message":"잘못된 요청입니다.","errors":[]}
            """;

    private OpenApiExamples() {
    }
}
