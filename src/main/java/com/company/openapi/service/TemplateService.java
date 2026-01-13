package com.company.openapi.service;

import com.company.openapi.model.entity.SpecificationTemplate;
import com.company.openapi.repository.TemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateService {

    private final TemplateRepository templateRepository;

    @Transactional(readOnly = true)
    public List<SpecificationTemplate> getTemplatesForTeam(UUID teamId) {
        // Получаем шаблоны команды + глобальные шаблоны
        List<SpecificationTemplate> templates = new ArrayList<>();
        templates.addAll(templateRepository.findByTeamIdOrTeamIsNull(teamId));
        log.info("Found templates for team {}: {}", teamId, templates.size());
        return templates;
    }

    @Transactional(readOnly = true)
    public List<SpecificationTemplate> getGlobalTemplates() {
        return templateRepository.findByTeamIsNullAndIsDefaultTrue();
    }
}
