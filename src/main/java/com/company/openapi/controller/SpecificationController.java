package com.company.openapi.controller;

import com.company.openapi.model.dto.*;
import com.company.openapi.model.entity.*;
import com.company.openapi.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    public String listSpecifications(Principal principal, Model model) {
        String username = principal.getName();
        List<Specification> specifications = specificationService.getSpecificationsForUser(username);
        List<Team> userTeams = teamService.getTeamsForUser(username);

        model.addAttribute("specifications", specifications);
        model.addAttribute("teams", userTeams);
        model.addAttribute("username", username);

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
}
