package com.company.openapi.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "specification_versions")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SpecificationVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "specification_id", nullable = false)
    private Specification specification;

    @Column(nullable = false)
    private String version;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Specification.ContentFormat format;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
