package com.company.openapi.controller;

import com.company.openapi.model.dto.TeamDto;
import com.company.openapi.model.dto.TeamMemberDto;
import com.company.openapi.model.entity.Team;
import com.company.openapi.model.entity.TeamMember;
import com.company.openapi.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/teams")
@RequiredArgsConstructor
@Slf4j
public class TeamController {

    private final TeamService teamService;

    // Список тестовых пользователей (можно вынести в конфиг)
    private static final List<String> AVAILABLE_USERS = Arrays.asList(
            "admin", "architect", "analyst", "reviewer", "developer"
    );

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String listTeams(Model model) {
        model.addAttribute("teams", teamService.getAllTeams());
        return "teams/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newTeamForm(Model model) {
        model.addAttribute("team", new TeamDto());
        return "teams/new";
    }

    @PostMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createTeam(@Valid @ModelAttribute("team") TeamDto teamDto,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        Team team = teamService.createTeam(teamDto, principal.getName());
        redirectAttributes.addFlashAttribute("success", "Команда '" + team.getName() + "' создана");
        return "redirect:/teams/" + team.getId();
    }

    @GetMapping("/{id}")
    public String viewTeam(@PathVariable UUID id, Principal principal, Model model) {
        Team team = teamService.getByIdWithDetails(id);

        // Получаем список пользователей, которые ещё не в команде
        List<String> membersUsernames = team.getMembers().stream()
                .map(TeamMember::getUsername)
                .collect(Collectors.toList());

        List<String> availableUsers = AVAILABLE_USERS.stream()
                .filter(user -> !membersUsernames.contains(user))
                .collect(Collectors.toList());

        boolean isAdmin = teamService.hasPermission(id, principal.getName(), TeamMember.Role.ADMIN);

        model.addAttribute("team", team);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("roles", TeamMember.Role.values());
        model.addAttribute("availableUsers", availableUsers);
        model.addAttribute("newMember", new TeamMemberDto());
        return "teams/view";
    }

    @PostMapping("/{id}/rename")
    @PreAuthorize("hasRole('ADMIN')")
    public String renameTeam(@PathVariable UUID id,
                             @RequestParam String name,
                             RedirectAttributes redirectAttributes) {
        teamService.rename(id, name);
        redirectAttributes.addFlashAttribute("success", "Команда переименована");
        return "redirect:/teams/" + id;
    }

    @PostMapping("/{id}/members")
    @PreAuthorize("hasRole('ADMIN')")
    public String addMember(@PathVariable UUID id,
                            @Valid @ModelAttribute TeamMemberDto memberDto,
                            RedirectAttributes redirectAttributes) {
        try {
            teamService.addMember(id, memberDto.getUsername(), memberDto.getRole());
            redirectAttributes.addFlashAttribute("success", "Участник добавлен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teams/" + id;
    }

    @PostMapping("/{teamId}/members/{memberId}/remove")
    @PreAuthorize("hasRole('ADMIN')")
    public String removeMember(@PathVariable UUID teamId,
                               @PathVariable UUID memberId,
                               RedirectAttributes redirectAttributes) {
        teamService.removeMember(teamId, memberId);
        redirectAttributes.addFlashAttribute("success", "Участник удалён");
        return "redirect:/teams/" + teamId;
    }
}
