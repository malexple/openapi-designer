package com.company.openapi.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class VersionChangeRequest {

    @NotNull
    private VersionType versionType;

    private String changeDescription;

    public enum VersionType {
        MAJOR, // Breaking changes
        MINOR, // New features, backwards compatible
        PATCH  // Bug fixes
    }
}
