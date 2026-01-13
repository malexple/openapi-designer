package com.company.openapi.model.dto;

import com.company.openapi.model.entity.Review;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor @AllArgsConstructor
public class CompleteReviewRequest {
    private Review.ReviewStatus status;
    private String comment;
}