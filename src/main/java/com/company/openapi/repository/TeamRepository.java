package com.company.openapi.repository;

import com.company.openapi.model.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TeamRepository extends JpaRepository<Team, UUID> {

    @Query("""
        SELECT t FROM Team t 
        JOIN t.members m 
        WHERE m.username = :username
        """)
    List<Team> findByMemberUsername(@Param("username") String username);
}
