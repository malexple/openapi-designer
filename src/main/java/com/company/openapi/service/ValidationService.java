package com.company.openapi.service;

import com.company.openapi.model.dto.ValidationResultDto;
import com.company.openapi.model.dto.ValidationResultDto.*;
import com.company.openapi.model.entity.Specification;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ValidationService {

    private final ObjectMapper jsonMapper = new ObjectMapper();
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    /**
     * Валидация OpenAPI спецификации с использованием swagger-parser
     */
    public ValidationResultDto validateSpecification(String content, Specification.ContentFormat format) {
        List<ValidationMessage> errors = new ArrayList<>();
        List<ValidationMessage> warnings = new ArrayList<>();

        // Проверка синтаксиса YAML/JSON
        if (!validateSyntax(content, format, errors)) {
            return ValidationResultDto.builder()
                    .valid(false)
                    .errors(errors)
                    .build();
        }

        // Парсинг и валидация OpenAPI
        ParseOptions parseOptions = new ParseOptions();
        parseOptions.setResolve(true);
        parseOptions.setResolveFully(true);

        SwaggerParseResult result = new OpenAPIV3Parser().readContents(content, null, parseOptions);
        OpenAPI openAPI = result.getOpenAPI();

        // Сбор ошибок и предупреждений от парсера
        if (result.getMessages() != null) {
            for (String message : result.getMessages()) {
                if (message.toLowerCase().contains("error")) {
                    errors.add(ValidationMessage.builder()
                            .message(message)
                            .severity(MessageSeverity.ERROR)
                            .build());
                } else {
                    warnings.add(ValidationMessage.builder()
                            .message(message)
                            .severity(MessageSeverity.WARNING)
                            .build());
                }
            }
        }

        // Дополнительная бизнес-валидация
        if (openAPI != null) {
            validateBusinessRules(openAPI, errors, warnings);
        }

        // Извлечение информации об API
        OpenApiInfo openApiInfo = extractOpenApiInfo(openAPI);

        return ValidationResultDto.builder()
                .valid(errors.isEmpty())
                .errors(errors)
                .warnings(warnings)
                .openApiInfo(openApiInfo)
                .build();
    }

    private boolean validateSyntax(String content, Specification.ContentFormat format,
                                   List<ValidationMessage> errors) {
        try {
            ObjectMapper mapper = format == Specification.ContentFormat.YAML ? yamlMapper : jsonMapper;
            mapper.readTree(content);
            return true;
        } catch (Exception e) {
            errors.add(ValidationMessage.builder()
                    .message("Синтаксическая ошибка " + format + ": " + e.getMessage())
                    .severity(MessageSeverity.ERROR)
                    .build());
            return false;
        }
    }

    private void validateBusinessRules(OpenAPI openAPI, List<ValidationMessage> errors,
                                       List<ValidationMessage> warnings) {
        // Проверка обязательных полей
        if (openAPI.getInfo() == null) {
            errors.add(ValidationMessage.builder()
                    .path("/info")
                    .message("Секция 'info' обязательна")
                    .severity(MessageSeverity.ERROR)
                    .build());
        } else {
            if (openAPI.getInfo().getTitle() == null || openAPI.getInfo().getTitle().isBlank()) {
                errors.add(ValidationMessage.builder()
                        .path("/info/title")
                        .message("Поле 'title' обязательно")
                        .severity(MessageSeverity.ERROR)
                        .build());
            }
            if (openAPI.getInfo().getVersion() == null || openAPI.getInfo().getVersion().isBlank()) {
                errors.add(ValidationMessage.builder()
                        .path("/info/version")
                        .message("Поле 'version' обязательно")
                        .severity(MessageSeverity.ERROR)
                        .build());
            }
        }

        // Проверка наличия paths
        if (openAPI.getPaths() == null || openAPI.getPaths().isEmpty()) {
            warnings.add(ValidationMessage.builder()
                    .path("/paths")
                    .message("API не содержит endpoint'ов")
                    .severity(MessageSeverity.WARNING)
                    .build());
        }

        // Проверка наличия описаний
        if (openAPI.getPaths() != null) {
            openAPI.getPaths().forEach((path, pathItem) -> {
                pathItem.readOperationsMap().forEach((method, operation) -> {
                    if (operation.getSummary() == null && operation.getDescription() == null) {
                        warnings.add(ValidationMessage.builder()
                                .path("/paths" + path + "/" + method.name().toLowerCase())
                                .message("Рекомендуется добавить описание операции")
                                .severity(MessageSeverity.WARNING)
                                .build());
                    }
                    if (operation.getOperationId() == null) {
                        warnings.add(ValidationMessage.builder()
                                .path("/paths" + path + "/" + method.name().toLowerCase())
                                .message("Рекомендуется указать operationId")
                                .severity(MessageSeverity.WARNING)
                                .build());
                    }
                });
            });
        }
    }

    private OpenApiInfo extractOpenApiInfo(OpenAPI openAPI) {
        if (openAPI == null) {
            return null;
        }

        return OpenApiInfo.builder()
                .title(Optional.ofNullable(openAPI.getInfo()).map(i -> i.getTitle()).orElse("N/A"))
                .version(Optional.ofNullable(openAPI.getInfo()).map(i -> i.getVersion()).orElse("N/A"))
                .description(Optional.ofNullable(openAPI.getInfo()).map(i -> i.getDescription()).orElse(null))
                .pathsCount(openAPI.getPaths() != null ? openAPI.getPaths().size() : 0)
                .schemasCount(openAPI.getComponents() != null && openAPI.getComponents().getSchemas() != null
                        ? openAPI.getComponents().getSchemas().size() : 0)
                .build();
    }

    /**
     * Конвертация между YAML и JSON
     */
    public String convertFormat(String content, Specification.ContentFormat from,
                                Specification.ContentFormat to) {
        try {
            ObjectMapper sourceMapper = from == Specification.ContentFormat.YAML ? yamlMapper : jsonMapper;
            ObjectMapper targetMapper = to == Specification.ContentFormat.YAML ? yamlMapper : jsonMapper;

            JsonNode tree = sourceMapper.readTree(content);
            return targetMapper.writerWithDefaultPrettyPrinter().writeValueAsString(tree);
        } catch (Exception e) {
            throw new IllegalArgumentException("Ошибка конвертации: " + e.getMessage(), e);
        }
    }
}
