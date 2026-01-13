package com.company.openapi.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "specifications")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Specification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContentFormat format;

    @Column(nullable = false)
    private Integer majorVersion;

    @Column(nullable = false)
    private Integer minorVersion;

    @Column(nullable = false)
    private Integer patchVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpecificationStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private SpecificationTemplate template;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(unique = true)
    private String publicLinkToken;

    @OneToMany(mappedBy = "specification", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SpecificationVersion> versions = new ArrayList<>();

    @OneToMany(mappedBy = "specification", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Review> reviews = new ArrayList<>();

    public String getVersionString() {
        return String.format("%d.%d.%d", majorVersion, minorVersion, patchVersion);
    }

    public void incrementMajorVersion() {
        this.majorVersion++;
        this.minorVersion = 0;
        this.patchVersion = 0;
    }

    public void incrementMinorVersion() {
        this.minorVersion++;
        this.patchVersion = 0;
    }

    public void incrementPatchVersion() {
        this.patchVersion++;
    }

    public enum ContentFormat {
        YAML, JSON
    }

    public enum SpecificationStatus {
        DRAFT, PENDING_REVIEW, APPROVED, REJECTED, PUBLISHED, DEPRECATED
    }
}
