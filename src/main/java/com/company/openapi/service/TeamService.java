package com.company.openapi.service;

import com.company.openapi.exception.ResourceNotFoundException;
import com.company.openapi.exception.ValidationException;
import com.company.openapi.model.dto.TeamDto;
import com.company.openapi.model.entity.Team;
import com.company.openapi.model.entity.TeamMember;
import com.company.openapi.repository.TeamMemberRepository;
import com.company.openapi.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;

    @Transactional(readOnly = true)
    public List<Team> getAllTeams() {
        // Используем fetch для загрузки связей
        return teamRepository.findAllWithMembersAndSpecifications();
    }

    @Transactional(readOnly = true)
    public Team getById(UUID id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Команда не найдена: " + id));
    }

    @Transactional(readOnly = true)
    public Team getByIdWithDetails(UUID id) {
        return teamRepository.findByIdWithMembersAndSpecifications(id)
                .orElseThrow(() -> new ResourceNotFoundException("Команда не найдена: " + id));
    }

    @Transactional(readOnly = true)
    public List<Team> getTeamsForUser(String username) {
        return teamRepository.findByMemberUsername(username);
    }

    @Transactional
    public Team createTeam(TeamDto dto, String createdBy) {
        Team team = Team.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .build();

        team = teamRepository.save(team);

        // Создатель становится админом команды
        TeamMember adminMember = TeamMember.builder()
                .team(team)
                .username(createdBy)
                .role(TeamMember.Role.ADMIN)
                .build();
        teamMemberRepository.save(adminMember);

        log.info("Team '{}' created by {}", team.getName(), createdBy);
        return team;
    }

    @Transactional
    public void addMember(UUID teamId, String username, TeamMember.Role role) {
        Team team = getById(teamId);

        // Проверяем, нет ли уже такого участника
        if (teamMemberRepository.existsByTeamIdAndUsername(teamId, username)) {
            throw new IllegalArgumentException("Пользователь уже состоит в команде");
        }

        TeamMember member = TeamMember.builder()
                .team(team)
                .username(username)
                .role(role)
                .build();

        teamMemberRepository.save(member);
        log.info("User '{}' added to team '{}' with role {}", username, team.getName(), role);
    }

    @Transactional
    public void removeMember(UUID teamId, UUID memberId) {
        TeamMember member = teamMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Участник не найден"));

        if (!member.getTeam().getId().equals(teamId)) {
            throw new IllegalArgumentException("Участник не принадлежит данной команде");
        }

        teamMemberRepository.delete(member);
        log.info("Member {} removed from team {}", memberId, teamId);
    }

    @Transactional
    public void deleteTeam(UUID teamId) {
        Team team = getById(teamId);
        teamRepository.delete(team);
        log.info("Team '{}' deleted", team.getName());
    }

    @Transactional(readOnly = true)
    public TeamMember.Role getUserRoleInTeam(UUID teamId, String username) {
        return teamMemberRepository.findByTeamIdAndUsername(teamId, username)
                .map(TeamMember::getRole)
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

    @Transactional
    public Team rename(UUID id, String newName) {
        Team team = getById(id);

        // Проверяем, что команда с таким именем не существует
        if (!team.getName().equals(newName) && teamRepository.existsByName(newName)) {
            throw new ValidationException("Команда с названием '" + newName + "' уже существует");
        }

        log.info("Team '{}' renamed to '{}'", team.getName(), newName);
        team.setName(newName);
        return teamRepository.save(team);
    }
}
