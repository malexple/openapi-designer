package com.company.openapi.repository;

import com.company.openapi.model.entity.SpecificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TemplateRepository extends JpaRepository<SpecificationTemplate, UUID> {

    @Query("SELECT t FROM SpecificationTemplate t WHERE t.team.id = :teamId OR t.team IS NULL")
    List<SpecificationTemplate> findByTeamIdOrTeamIsNull(@Param("teamId") UUID teamId);

    List<SpecificationTemplate> findByTeamIsNullAndIsDefaultTrue();
}
