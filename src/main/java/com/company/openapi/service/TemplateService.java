package com.company.openapi.service;

import com.company.openapi.model.entity.SpecificationTemplate;
import com.company.openapi.repository.TemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final TemplateRepository templateRepository;

    @Transactional(readOnly = true)
    public List<SpecificationTemplate> getTemplatesForTeam(UUID teamId) {
        return templateRepository.findByTeamIdOrTeamIsNull(teamId);
    }

    @Transactional(readOnly = true)
    public List<SpecificationTemplate> getGlobalTemplates() {
        return templateRepository.findByTeamIsNullAndIsDefaultTrue();
    }
}
