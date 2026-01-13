package com.company.openapi.repository;

import com.company.openapi.model.entity.SpecificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TemplateRepository extends JpaRepository<SpecificationTemplate, UUID> {

    // Шаблоны для команды: привязанные к команде + глобальные
    @Query("""
        SELECT DISTINCT t FROM SpecificationTemplate t 
        LEFT JOIN t.teams team 
        WHERE team.id = :teamId OR t.global = true
        """)
    List<SpecificationTemplate> findAvailableForTeam(@Param("teamId") UUID teamId);

    // Все шаблоны с загруженными командами
    @Query("SELECT DISTINCT t FROM SpecificationTemplate t LEFT JOIN FETCH t.teams")
    List<SpecificationTemplate> findAllWithTeams();

    // Один шаблон с командами
    @Query("SELECT t FROM SpecificationTemplate t LEFT JOIN FETCH t.teams WHERE t.id = :id")
    Optional<SpecificationTemplate> findByIdWithTeams(@Param("id") UUID id);

    // Глобальные шаблоны
    List<SpecificationTemplate> findByGlobalTrue();

    boolean existsByName(String name);
}
