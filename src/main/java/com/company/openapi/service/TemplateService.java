package com.company.openapi.service;

import com.company.openapi.exception.ResourceNotFoundException;
import com.company.openapi.exception.ValidationException;
import com.company.openapi.model.entity.Specification;
import com.company.openapi.model.entity.SpecificationTemplate;
import com.company.openapi.model.entity.Team;
import com.company.openapi.repository.TeamRepository;
import com.company.openapi.repository.TemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateService {

    private final TemplateRepository templateRepository;
    private final TeamRepository teamRepository;

    @Transactional(readOnly = true)
    public List<SpecificationTemplate> getAllTemplates() {
        return templateRepository.findAllWithTeams();
    }

    @Transactional(readOnly = true)
    public List<SpecificationTemplate> getTemplatesForTeam(UUID teamId) {
        return templateRepository.findAvailableForTeam(teamId);
    }

    @Transactional(readOnly = true)
    public SpecificationTemplate getById(UUID id) {
        return templateRepository.findByIdWithTeams(id)
                .orElseThrow(() -> new ResourceNotFoundException("Шаблон не найден: " + id));
    }

    @Transactional
    public SpecificationTemplate create(String name, String description, String content,
                                        Specification.ContentFormat format, boolean global,
                                        List<UUID> teamIds, String createdBy) {
        if (templateRepository.existsByName(name)) {
            throw new ValidationException("Шаблон с таким названием уже существует");
        }

        SpecificationTemplate template = SpecificationTemplate.builder()
                .name(name)
                .description(description)
                .content(content)
                .format(format)
                .global(global)
                .createdBy(createdBy)
                .build();

        // Привязываем к командам
        if (teamIds != null && !teamIds.isEmpty()) {
            Set<Team> teams = new HashSet<>(teamRepository.findAllById(teamIds));
            template.setTeams(teams);
        }

        template = templateRepository.save(template);
        log.info("Template '{}' created by {}", name, createdBy);
        return template;
    }

    @Transactional
    public SpecificationTemplate update(UUID id, String name, String description, String content,
                                        Specification.ContentFormat format, boolean global,
                                        List<UUID> teamIds) {
        SpecificationTemplate template = getById(id);

        template.setName(name);
        template.setDescription(description);
        template.setContent(content);
        template.setFormat(format);
        template.setGlobal(global);

        // Обновляем команды
        if (teamIds != null) {
            Set<Team> teams = new HashSet<>(teamRepository.findAllById(teamIds));
            template.setTeams(teams);
        } else {
            template.getTeams().clear();
        }

        log.info("Template '{}' updated", name);
        return templateRepository.save(template);
    }

    @Transactional
    public void delete(UUID id) {
        SpecificationTemplate template = getById(id);
        templateRepository.delete(template);
        log.info("Template '{}' deleted", template.getName());
    }
}
