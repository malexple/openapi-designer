package com.company.openapi.controller;

import com.company.openapi.exception.ValidationException;
import com.company.openapi.model.dto.TeamDto;
import com.company.openapi.model.dto.TeamMemberDto;
import com.company.openapi.model.entity.Team;
import com.company.openapi.model.entity.TeamMember;
import com.company.openapi.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.UUID;

@Controller
@RequestMapping("/teams")
@RequiredArgsConstructor
@Slf4j
public class TeamController {

    private final TeamService teamService;

    /**
     * Список всех команд (для админа)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String listTeams(Model model) {
        model.addAttribute("teams", teamService.getAllTeams());
        return "teams/list";
    }

    /**
     * Форма создания новой команды
     */
    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newTeamForm(Model model) {
        model.addAttribute("team", new TeamDto());
        return "teams/new";
    }

    /**
     * Создание команды
     */
    @PostMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createTeam(@Valid @ModelAttribute("team") TeamDto teamDto,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        Team team = teamService.createTeam(teamDto, principal.getName());
        redirectAttributes.addFlashAttribute("success", "Команда '" + team.getName() + "' создана");
        return "redirect:/teams/" + team.getId();
    }

    /**
     * Просмотр команды
     */
    @GetMapping("/{id}")
    public String viewTeam(@PathVariable UUID id, Principal principal, Model model) {
        Team team = teamService.getByIdWithDetails(id);  // <-- изменено
        boolean isAdmin = teamService.hasPermission(id, principal.getName(), TeamMember.Role.ADMIN);

        model.addAttribute("team", team);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("roles", TeamMember.Role.values());
        model.addAttribute("newMember", new TeamMemberDto());

        return "teams/view";
    }

    /**
     * Добавление участника в команду
     */
    @PostMapping("/{id}/members")
    @PreAuthorize("hasRole('ADMIN')")
    public String addMember(@PathVariable UUID id,
                            @Valid @ModelAttribute TeamMemberDto memberDto,
                            RedirectAttributes redirectAttributes) {
        teamService.addMember(id, memberDto.getUsername(), memberDto.getRole());
        redirectAttributes.addFlashAttribute("success", "Участник добавлен");
        return "redirect:/teams/" + id;
    }

    /**
     * Удаление участника из команды
     */
    @PostMapping("/{teamId}/members/{memberId}/remove")
    @PreAuthorize("hasRole('ADMIN')")
    public String removeMember(@PathVariable UUID teamId,
                               @PathVariable UUID memberId,
                               RedirectAttributes redirectAttributes) {
        teamService.removeMember(teamId, memberId);
        redirectAttributes.addFlashAttribute("success", "Участник удалён");
        return "redirect:/teams/" + teamId;
    }

    /**
     * Удаление команды
     */
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTeam(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        teamService.deleteTeam(id);
        redirectAttributes.addFlashAttribute("success", "Команда удалена");
        return "redirect:/teams";
    }

    @PostMapping("/{id}/rename")
    public String rename(@PathVariable UUID id,
                         @RequestParam String name,
                         RedirectAttributes redirectAttributes) {
        try {
            Team team = teamService.rename(id, name);
            redirectAttributes.addFlashAttribute("success", "Команда переименована в '" + team.getName() + "'");
        } catch (ValidationException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teams/" + id;
    }
}
