USE `interviewroomv2test`;

CREATE TABLE `learning_materials` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(255) NOT NULL,
    `type` ENUM('BOOK', 'DOCUMENT', 'LECTURE', 'OTHER') NOT NULL,
    `url` VARCHAR(2048) NULL,
    `note` VARCHAR(500) NULL,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `question_learning_materials` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `question_id` BIGINT NOT NULL,
    `material_id` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_question_learning_materials_question_material` (`question_id`, `material_id`),
    KEY `idx_question_learning_materials_material_id` (`material_id`),
    CONSTRAINT `fk_question_learning_materials_question`
        FOREIGN KEY (`question_id`) REFERENCES `interview_questions` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_question_learning_materials_material`
        FOREIGN KEY (`material_id`) REFERENCES `learning_materials` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
