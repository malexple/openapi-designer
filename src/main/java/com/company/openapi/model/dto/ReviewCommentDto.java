package com.company.openapi.model.dto;

import com.company.openapi.model.entity.ReviewComment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ReviewCommentDto {

    @NotBlank
    private String path;

    @NotNull
    private ReviewComment.CommentType type;

    @NotBlank
    private String message;
}
