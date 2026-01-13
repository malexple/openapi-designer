package com.company.openapi.repository;

import com.company.openapi.model.entity.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SpecificationRepository extends JpaRepository<Specification, UUID> {

    List<Specification> findByTeamIdOrderByUpdatedAtDesc(UUID teamId);

    Optional<Specification> findByPublicLinkToken(String token);

    @Query("""
        SELECT s FROM Specification s 
        JOIN FETCH s.team t 
        JOIN t.members m 
        WHERE m.username = :username 
        ORDER BY s.updatedAt DESC
        """)
    List<Specification> findAccessibleByUser(@Param("username") String username);

    @Query("""
        SELECT s FROM Specification s 
        JOIN FETCH s.team t
        WHERE s.status = 'PENDING_REVIEW' 
        AND t.id IN (
            SELECT t2.id FROM Team t2 
            JOIN t2.members m 
            WHERE m.username = :username 
            AND m.role IN ('REVIEWER', 'ARCHITECT', 'ADMIN')
        )
        """)
    List<Specification> findPendingReviewForUser(@Param("username") String username);

    boolean existsByTeamIdAndName(UUID teamId, String name);
}
