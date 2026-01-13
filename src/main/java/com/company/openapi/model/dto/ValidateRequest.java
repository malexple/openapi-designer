package com.company.openapi.model.dto;

import com.company.openapi.model.entity.Specification;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidateRequest {
    private String content;
    private Specification.ContentFormat format;
}