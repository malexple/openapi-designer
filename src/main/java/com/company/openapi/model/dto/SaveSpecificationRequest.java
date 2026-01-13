package com.company.openapi.model.dto;

import com.company.openapi.model.entity.Specification;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaveSpecificationRequest {

    @NotBlank(message = "Содержимое спецификации не может быть пустым")
    private String content;

    @NotNull(message = "Формат спецификации обязателен")
    private Specification.ContentFormat format;

    @NotNull(message = "Информация о версии обязательна")
    @Valid
    private VersionChangeRequest versionChange;
}
