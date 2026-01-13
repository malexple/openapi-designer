package com.company.openapi.model.dto;

import com.company.openapi.model.entity.Specification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SpecificationDto {

    private UUID id;

    @NotBlank(message = "Название спецификации обязательно")
    private String name;

    private String description;

    @NotBlank(message = "Содержимое спецификации обязательно")
    private String content;

    @NotNull
    private Specification.ContentFormat format;

    private String version;
    private Specification.SpecificationStatus status;
    private UUID teamId;
    private String teamName;
    private UUID templateId;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String publicLink;
}
