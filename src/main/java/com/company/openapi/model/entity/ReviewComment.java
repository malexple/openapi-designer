package com.company.openapi.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "review_comments")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ReviewComment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id", nullable = false)
    private Review review;

    @Column(nullable = false)
    private String path; // JSON path к элементу спецификации, например "/paths/users/get"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CommentType type;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    private String author;

    @CreationTimestamp
    private LocalDateTime createdAt;

    private boolean resolved;

    public enum CommentType {
        ERROR, WARNING, SUGGESTION, QUESTION
    }
}
