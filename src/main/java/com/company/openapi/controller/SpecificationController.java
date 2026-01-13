package com.company.openapi.controller;

import com.company.openapi.model.dto.*;
import com.company.openapi.model.entity.*;
import com.company.openapi.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Controller
@RequestMapping("/specifications")
@RequiredArgsConstructor
public class SpecificationController {

    private final SpecificationService specificationService;
    private final ValidationService validationService;
    private final TemplateService templateService;
    private final TeamService teamService;


    @GetMapping
    public String list(@RequestParam(required = false) UUID teamId,
                Model model, Principal principal) {
            String username = principal.getName();
            List<Team> userTeams = teamService.getTeamsForUser(username);

            // Если команд нет — показываем пустую страницу
            if (userTeams.isEmpty()) {
                model.addAttribute("specifications", List.of());
                model.addAttribute("teams", List.of());
                model.addAttribute("selectedTeam", null);
                return "specifications/list";
            }

            // Определяем выбранную команду
            Team selectedTeam;
            if (teamId != null) {
                // Команда указана в URL
                selectedTeam = userTeams.stream()
                        .filter(t -> t.getId().equals(teamId))
                        .findFirst()
                        .orElse(userTeams.get(0));
            } else if (userTeams.size() == 1) {
                // Только одна команда — выбираем автоматически
                selectedTeam = userTeams.get(0);
            } else {
                // Несколько команд — показываем выбор
                model.addAttribute("teams", userTeams);
                model.addAttribute("selectedTeam", null);
                model.addAttribute("specifications", List.of());
                return "specifications/list";
            }

            // Загружаем спецификации выбранной команды
            List<Specification> specifications = specificationService.getByTeamId(selectedTeam.getId());

            model.addAttribute("teams", userTeams);
            model.addAttribute("selectedTeam", selectedTeam);
            model.addAttribute("specifications", specifications);
            model.addAttribute("templates", templateService.getTemplatesForTeam(selectedTeam.getId()));

            return "specifications/list";
        }


    @GetMapping("/new")
    public String newSpecificationForm(@RequestParam UUID teamId,
                                       Principal principal,
                                       Model model) {
        log.info("Creating new specification form for team: {}", teamId);

        Team team = teamService.getById(teamId);
        log.info("Found team: {}", team.getName());

        List<SpecificationTemplate> templates = templateService.getTemplatesForTeam(teamId);
        log.info("Found {} templates", templates.size());

        model.addAttribute("team", team);
        model.addAttribute("templates", templates);

        return "specifications/new";
    }

    @PostMapping("/new")
    public String createSpecification(@RequestParam UUID teamId,
                                      @RequestParam(required = false) UUID templateId,
                                      @RequestParam String name,
                                      Principal principal,
                                      RedirectAttributes redirectAttributes) {
        Specification spec = specificationService.createFromTemplate(
                teamId, templateId, name, principal.getName());

        redirectAttributes.addFlashAttribute("success", "Спецификация создана");
        return "redirect:/specifications/" + spec.getId() + "/edit";
    }

    @GetMapping("/{id}/edit")
    public String editSpecification(@PathVariable UUID id,
                                    Principal principal,
                                    Model model) {
        Specification spec = specificationService.getById(id);

        model.addAttribute("specification", spec);
        model.addAttribute("formats", Specification.ContentFormat.values());
        model.addAttribute("versionTypes", VersionChangeRequest.VersionType.values());

        return "specifications/editor";
    }

    @PostMapping("/{id}/save")
    @ResponseBody
    public SaveResultDto saveSpecification(@PathVariable UUID id,
                                           @RequestBody @Valid SaveSpecificationRequest request,
                                           Principal principal) {
        try {
            Specification saved = specificationService.save(
                    id,
                    request.getContent(),
                    request.getFormat(),
                    request.getVersionChange(),
                    principal.getName()
            );

            return SaveResultDto.builder()
                    .success(true)
                    .version(saved.getVersionString())
                    .message("Сохранено успешно")
                    .build();
        } catch (Exception e) {
            return SaveResultDto.builder()
                    .success(false)
                    .message(e.getMessage())
                    .build();
        }
    }

    @PostMapping("/{id}/validate")
    @ResponseBody
    public ValidationResultDto validateSpecification(@PathVariable UUID id,
                                                     @RequestBody ValidateRequest request) {
        return validationService.validateSpecification(request.getContent(), request.getFormat());
    }

    @PostMapping("/{id}/generate-link")
    @ResponseBody
    public PublicLinkDto generatePublicLink(@PathVariable UUID id,
                                            Principal principal) {
        String token = specificationService.generatePublicLink(id);
        return new PublicLinkDto(token, "/public/specifications/" + token);
    }

    @PostMapping("/{id}/submit-review")
    public String submitForReview(@PathVariable UUID id,
                                  Principal principal,
                                  RedirectAttributes redirectAttributes) {
        specificationService.submitForReview(id, principal.getName());
        redirectAttributes.addFlashAttribute("success", "Спецификация отправлена на ревью");
        return "redirect:/specifications/" + id + "/edit";
    }

    @PostMapping("/convert")
    @ResponseBody
    public ConvertResultDto convertFormat(@RequestBody ConvertRequest request) {
        String converted = validationService.convertFormat(
                request.getContent(), request.getFrom(), request.getTo());
        return new ConvertResultDto(converted);
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable UUID id, Model model, Principal principal) {
        Specification spec = specificationService.getById(id);

        // Проверка доступа к спецификации
        String username = principal.getName();
        List<Team> userTeams = teamService.getTeamsForUser(username);
        boolean hasAccess = userTeams.stream()
                .anyMatch(t -> t.getId().equals(spec.getTeam().getId()));

        if (!hasAccess) {
            throw new AccessDeniedException("Нет доступа к этой спецификации");
        }

        model.addAttribute("specification", spec);
        model.addAttribute("team", spec.getTeam());

        return "specifications/editor";
    }
}
