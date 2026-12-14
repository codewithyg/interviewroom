package com.interviewroom.question.domain;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true, description = """
        - `NOT_REVIEWED`: 복습 전 상태. 새 질문의 기본값
        - `NEEDS_REVIEW`: 복습이 필요한 상태
        - `REVIEWED`: 복습을 완료한 상태
        """)
public enum ReviewStatus {
    NOT_REVIEWED,
    NEEDS_REVIEW,
    REVIEWED
}
