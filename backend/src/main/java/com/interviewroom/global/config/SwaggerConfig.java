package com.interviewroom.global.config;

import com.interviewroom.global.exception.ErrorResponse;
import com.interviewroom.material.dto.LearningMaterialRequest;
import com.interviewroom.question.dto.QuestionCreateRequest;
import com.interviewroom.question.dto.QuestionUpdateRequest;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.joining;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Configuration
public class SwaggerConfig {

    private static final String RESPONSE_REF = "#/components/responses/";
    public static final String QUESTION_NOT_FOUND = RESPONSE_REF + "QuestionNotFound";
    public static final String MATERIAL_NOT_FOUND = RESPONSE_REF + "MaterialNotFound";
    public static final String QUESTION_OR_MATERIAL_NOT_FOUND = RESPONSE_REF + "QuestionOrMaterialNotFound";
    public static final String INVALID_QUESTION_ID = RESPONSE_REF + "InvalidQuestionId";
    public static final String INVALID_MATERIAL_ID = RESPONSE_REF + "InvalidMaterialId";
    public static final String INVALID_QUESTION_OR_MATERIAL_ID = RESPONSE_REF + "InvalidQuestionOrMaterialId";

    @Bean
    public OpenAPI interviewRoomOpenAPI() {
        return new OpenAPI()
                .components(sharedErrorResponses())
                .info(new Info()
                        .title("InterviewRoom API")
                        .description("V1 질문 관리, V2 질문 탐색, V3 복습 관리, V4 학습 자료 API")
                        .version("v4"));
    }

    private Components sharedErrorResponses() {
        var components = new Components();
        ModelConverters.getInstance(true).readAll(ErrorResponse.class).forEach(components::addSchemas);

        var questionNotFound = ErrorResponse.of(404, "존재하지 않는 면접 질문입니다.");
        var materialNotFound = ErrorResponse.of(404, "존재하지 않는 학습 자료입니다.");
        addResponse(components, QUESTION_NOT_FOUND, "존재하지 않는 질문",
                errorJson(ErrorResponse.class).example(questionNotFound));
        addResponse(components, MATERIAL_NOT_FOUND, "존재하지 않는 학습 자료",
                errorJson(ErrorResponse.class).example(materialNotFound));
        addResponse(components, QUESTION_OR_MATERIAL_NOT_FOUND, "존재하지 않는 질문 또는 학습 자료",
                errorJson(ErrorResponse.class)
                        .addExamples("질문 없음", new Example().description("질문 없음").value(questionNotFound))
                        .addExamples("자료 없음", new Example().description("자료 없음").value(materialNotFound)));
        addResponse(components, INVALID_QUESTION_ID, "정수로 변환할 수 없는 질문 ID",
                invalidIdJson("questionId"));
        addResponse(components, INVALID_MATERIAL_ID, "정수로 변환할 수 없는 자료 ID",
                invalidIdJson("materialId"));
        addResponse(components, INVALID_QUESTION_OR_MATERIAL_ID, "정수로 변환할 수 없는 질문 또는 자료 ID",
                errorJson(ErrorResponse.class)
                        .addExamples("잘못된 질문 ID", new Example().value(invalidId("questionId")))
                        .addExamples("잘못된 자료 ID", new Example().value(invalidId("materialId"))));
        return components;
    }

    private void addResponse(Components components, String ref, String description, MediaType json) {
        components.addResponses(ref.substring(RESPONSE_REF.length()), new ApiResponse()
                .description(description)
                .content(new Content().addMediaType(APPLICATION_JSON_VALUE, json)));
    }

    private MediaType invalidIdJson(String field) {
        return errorJson(ErrorResponse.class).example(invalidId(field));
    }

    private ErrorResponse invalidId(String field) {
        return ErrorResponse.of(400, "잘못된 요청입니다.",
                List.of(new ErrorResponse.FieldErrorResponse(field, "올바른 형식으로 입력해주세요.")));
    }

    private MediaType errorJson(Class<?> schema) {
        return new MediaType().schema(new Schema<>().$ref("#/components/schemas/" + schema.getSimpleName()));
    }

    @Bean
    public OpenApiCustomizer requestSchemaConstraints() {
        return openApi -> {
            if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
                return;
            }
            var schemas = openApi.getComponents().getSchemas();
            Schema<?> materialRequest = schemas.get(LearningMaterialRequest.class.getSimpleName());
            if (materialRequest != null) {
                // springdoc takes @Size.min (0) even though @NotBlank and @HttpUrl reject empty strings.
                materialRequest.getProperties().get("title").setMinLength(1);
                materialRequest.getProperties().get("url").setMinLength(1);
            }
            for (Class<?> requestType : List.of(QuestionCreateRequest.class, QuestionUpdateRequest.class)) {
                Schema<?> request = schemas.get(requestType.getSimpleName());
                if (request == null) {
                    continue;
                }
                request.getProperties().get("question").setMinLength(1);
                for (String field : List.of("category", "difficulty", "questionType")) {
                    Schema<?> names = request.getProperties().get(field);
                    request.getProperties().put(field, enumInputSchema(names));
                }
            }
        };
    }

    private Schema<?> enumInputSchema(Schema<?> names) {
        // Jackson accepts an enum name or its zero-based declaration index in these request bodies.
        int size = names.getEnum().size();
        String namePattern = names.getEnum().stream().map(Object::toString).collect(joining("|"));
        String ordinalPattern = IntStream.range(0, size).mapToObj(Integer::toString).collect(joining("|"));

        IntegerSchema ordinals = new IntegerSchema();
        ordinals.setMinimum(BigDecimal.ZERO);
        ordinals.setMaximum(BigDecimal.valueOf(size - 1));
        StringSchema strings = new StringSchema();
        strings.setPattern("^[\\x00-\\x20]*(?:" + namePattern + "|" + ordinalPattern + ")[\\x00-\\x20]*$");

        Schema<?> acceptedValues = new Schema<>();
        String description = names.getDescription() == null ? "" : names.getDescription() + ". ";
        acceptedValues.setDescription(description + "JSON 정수 또는 숫자 문자열 0~"
                + (size - 1) + "은 허용값에 표시된 순서의 번호입니다.");
        acceptedValues.setAnyOf(List.of(names, ordinals, strings));
        return acceptedValues;
    }
}
