package com.company.openapi.repository;

import com.company.openapi.model.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, UUID> {

    Optional<TeamMember> findByTeamIdAndUsername(UUID teamId, String username);

    boolean existsByTeamIdAndUsername(UUID teamId, String username);
}
