package com.company.openapi.controller;

import com.company.openapi.model.entity.Specification;
import com.company.openapi.model.entity.SpecificationTemplate;
import com.company.openapi.model.entity.Team;
import com.company.openapi.service.TeamService;
import com.company.openapi.service.TemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/templates")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class TemplateController {

    private final TemplateService templateService;
    private final TeamService teamService;

    @GetMapping
    public String listTemplates(Model model) {
        List<SpecificationTemplate> templates = templateService.getAllTemplates();
        model.addAttribute("templates", templates);
        return "templates/list";
    }

    @GetMapping("/new")
    public String newTemplateForm(Model model) {
        model.addAttribute("teams", teamService.getAllTeams());
        model.addAttribute("formats", Specification.ContentFormat.values());
        return "templates/edit";
    }

    @PostMapping("/new")
    public String createTemplate(@RequestParam String name,
                                 @RequestParam(required = false) String description,
                                 @RequestParam String content,
                                 @RequestParam Specification.ContentFormat format,
                                 @RequestParam(required = false, defaultValue = "false") boolean global,
                                 @RequestParam(required = false) List<UUID> teamIds,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        templateService.create(name, description, content, format, global, teamIds, principal.getName());
        redirectAttributes.addFlashAttribute("success", "Шаблон '" + name + "' создан");
        return "redirect:/templates";
    }

    @GetMapping("/{id}/edit")
    public String editTemplateForm(@PathVariable UUID id, Model model) {
        SpecificationTemplate template = templateService.getById(id);
        model.addAttribute("template", template);
        model.addAttribute("teams", teamService.getAllTeams());
        model.addAttribute("formats", Specification.ContentFormat.values());
        return "templates/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateTemplate(@PathVariable UUID id,
                                 @RequestParam String name,
                                 @RequestParam(required = false) String description,
                                 @RequestParam String content,
                                 @RequestParam Specification.ContentFormat format,
                                 @RequestParam(required = false, defaultValue = "false") boolean global,
                                 @RequestParam(required = false) List<UUID> teamIds,
                                 RedirectAttributes redirectAttributes) {
        templateService.update(id, name, description, content, format, global, teamIds);
        redirectAttributes.addFlashAttribute("success", "Шаблон обновлён");
        return "redirect:/templates";
    }

    @PostMapping("/{id}/delete")
    public String deleteTemplate(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        templateService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Шаблон удалён");
        return "redirect:/templates";
    }
}
