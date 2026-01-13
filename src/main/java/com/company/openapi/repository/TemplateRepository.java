package com.company.openapi.repository;

import com.company.openapi.model.entity.SpecificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TemplateRepository extends JpaRepository<SpecificationTemplate, UUID> {

    List<SpecificationTemplate> findByTeamIdOrTeamIsNull(UUID teamId);

    List<SpecificationTemplate> findByTeamIsNullAndIsDefaultTrue();
}
