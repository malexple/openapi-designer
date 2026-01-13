package com.company.openapi.service;

import com.company.openapi.exception.ResourceNotFoundException;
import com.company.openapi.model.entity.Team;
import com.company.openapi.model.entity.TeamMember;
import com.company.openapi.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;

    @Transactional(readOnly = true)
    public Team getById(UUID id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Команда не найдена: " + id));
    }

    @Transactional(readOnly = true)
    public List<Team> getTeamsForUser(String username) {
        return teamRepository.findByMemberUsername(username);
    }

    @Transactional(readOnly = true)
    public TeamMember.Role getUserRoleInTeam(UUID teamId, String username) {
        Team team = getById(teamId);
        return team.getMembers().stream()
                .filter(m -> m.getUsername().equals(username))
                .map(TeamMember::getRole)
                .findFirst()
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public boolean hasPermission(UUID teamId, String username, TeamMember.Role... allowedRoles) {
        TeamMember.Role userRole = getUserRoleInTeam(teamId, username);
        if (userRole == null) return false;

        for (TeamMember.Role role : allowedRoles) {
            if (userRole == role) return true;
        }
        return false;
    }
}
