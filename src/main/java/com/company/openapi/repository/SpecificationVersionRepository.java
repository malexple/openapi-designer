package com.company.openapi.repository;

import com.company.openapi.model.entity.SpecificationVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SpecificationVersionRepository extends JpaRepository<SpecificationVersion, UUID> {

    List<SpecificationVersion> findBySpecificationIdOrderByCreatedAtDesc(UUID specificationId);
}
