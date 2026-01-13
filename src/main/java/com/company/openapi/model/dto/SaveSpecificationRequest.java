package com.company.openapi.model.dto;

import com.company.openapi.model.entity.Review;
import com.company.openapi.model.entity.Specification;
import lombok.*;

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SaveSpecificationRequest {
    private String content;
    private Specification.ContentFormat format;
    private VersionChangeRequest versionChange;
}
