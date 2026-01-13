package com.company.openapi.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "specification_templates")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SpecificationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Specification.ContentFormat format = Specification.ContentFormat.YAML;

    // ManyToMany связь с командами
    @ManyToMany
    @JoinTable(
            name = "template_teams",
            joinColumns = @JoinColumn(name = "template_id"),
            inverseJoinColumns = @JoinColumn(name = "team_id")
    )
    @Builder.Default
    private Set<Team> teams = new HashSet<>();

    // Глобальный шаблон (доступен всем командам)
    @Builder.Default
    private boolean global = false;

    private String createdBy;
}
