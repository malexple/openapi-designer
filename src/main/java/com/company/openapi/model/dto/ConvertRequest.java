package com.company.openapi.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.company.openapi.model.entity.Specification;

@Data
@NoArgsConstructor @AllArgsConstructor
public class ConvertRequest {
    private String content;
    private Specification.ContentFormat from;
    private Specification.ContentFormat to;
}