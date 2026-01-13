package com.company.openapi.model.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ValidationResultDto {

    private boolean valid;

    @Builder.Default
    private List<ValidationMessage> errors = new ArrayList<>();

    @Builder.Default
    private List<ValidationMessage> warnings = new ArrayList<>();

    private OpenApiInfo openApiInfo;

    @Data
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class ValidationMessage {
        private String path;
        private String message;
        private MessageSeverity severity;
    }

    public enum MessageSeverity {
        ERROR, WARNING, INFO
    }

    @Data
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class OpenApiInfo {
        private String title;
        private String version;
        private String description;
        private int pathsCount;
        private int schemasCount;
    }
}
