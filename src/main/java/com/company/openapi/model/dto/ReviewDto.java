package com.company.openapi.model.dto;

import com.company.openapi.model.entity.Review;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ReviewDto {
    private UUID id;
    private UUID specificationId;
    private String specificationVersion;
    private String reviewer;
    private Review.ReviewStatus status;
    private String generalComment;
}
