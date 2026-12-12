USE `interviewroomv2test`;

ALTER TABLE `interview_questions`
    ADD COLUMN `favorite` BIT(1) NOT NULL DEFAULT b'0',
    ADD COLUMN `review_status` ENUM('NEEDS_REVIEW', 'NOT_REVIEWED', 'REVIEWED') NOT NULL DEFAULT 'NOT_REVIEWED',
    ADD COLUMN `last_reviewed_at` DATETIME(6) NULL DEFAULT NULL;

SHOW FULL COLUMNS FROM `interview_questions`
    WHERE Field IN ('favorite', 'review_status', 'last_reviewed_at');

SELECT COUNT(*) AS total_questions,
       COUNT(CASE WHEN `favorite` = b'0'
                       AND `review_status` = 'NOT_REVIEWED'
                       AND `last_reviewed_at` IS NULL THEN 1 END) AS initialized_questions
FROM `interview_questions`;
