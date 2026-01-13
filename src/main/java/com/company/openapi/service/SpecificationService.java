package com.company.openapi.service;

import com.company.openapi.exception.ResourceNotFoundException;
import com.company.openapi.exception.ValidationException;
import com.company.openapi.model.dto.*;
import com.company.openapi.model.entity.*;
import com.company.openapi.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpecificationService {

    private final SpecificationRepository specificationRepository;
    private final SpecificationVersionRepository versionRepository;
    private final TeamRepository teamRepository;
    private final TemplateRepository templateRepository;
    private final ValidationService validationService;
    private final VersioningService versioningService;

    // ... все существующие методы остаются без изменений ...

    @Transactional(readOnly = true)
    public List<Specification> getSpecificationsForTeam(UUID teamId) {
        return specificationRepository.findByTeamIdOrderByUpdatedAtDesc(teamId);
    }

    @Transactional(readOnly = true)
    public List<Specification> getSpecificationsForUser(String username) {
        return specificationRepository.findAccessibleByUser(username);
    }

    @Transactional(readOnly = true)
    public Specification getById(UUID id) {
        return specificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Спецификация не найдена: " + id));
    }

    @Transactional(readOnly = true)
    public Specification getByPublicLink(String token) {
        return specificationRepository.findByPublicLinkToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Спецификация не найдена"));
    }

    @Transactional
    public Specification createFromTemplate(UUID teamId, UUID templateId, String name,
                                            String createdBy) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Команда не найдена: " + teamId));

        SpecificationTemplate template = templateId != null
                ? templateRepository.findById(templateId).orElse(team.getDefaultTemplate())
                : team.getDefaultTemplate();

        String content = template != null ? template.getContent() : getDefaultTemplate();
        Specification.ContentFormat format = template != null
                ? template.getFormat()
                : Specification.ContentFormat.YAML;

        Specification spec = Specification.builder()
                .name(name)
                .content(content)
                .format(format)
                .majorVersion(1)
                .minorVersion(0)
                .patchVersion(0)
                .status(Specification.SpecificationStatus.DRAFT)
                .team(team)
                .template(template)
                .createdBy(createdBy)
                .build();

        return specificationRepository.save(spec);
    }

    @Transactional
    public Specification save(UUID specId, String content, Specification.ContentFormat format,
                              VersionChangeRequest versionChange, String updatedBy) {
        Specification spec = getById(specId);

        // Валидация контента
        ValidationResultDto validationResult = validationService.validateSpecification(content, format);
        if (!validationResult.isValid()) {
            throw new ValidationException("Спецификация содержит ошибки валидации", validationResult.getErrors());
        }

        // Сохраняем историю версий перед изменением
        saveVersionHistory(spec);

        // Инкрементируем версию
        if (versionChange != null && versionChange.getVersionType() != null) {
            versioningService.incrementVersion(spec, versionChange.getVersionType());
        } else {
            // По умолчанию PATCH
            versioningService.incrementVersion(spec, VersionChangeRequest.VersionType.PATCH);
        }

        // Обновляем содержимое
        spec.setContent(content);
        spec.setFormat(format);
        spec.setUpdatedBy(updatedBy);
        spec.setUpdatedAt(LocalDateTime.now());

        // Сбрасываем статус на DRAFT если был одобрен/опубликован
        if (spec.getStatus() == Specification.SpecificationStatus.APPROVED ||
                spec.getStatus() == Specification.SpecificationStatus.PUBLISHED) {
            spec.setStatus(Specification.SpecificationStatus.DRAFT);
        }

        log.info("Спецификация {} сохранена пользователем {}, версия {}",
                specId, updatedBy, spec.getVersionString());

        return specificationRepository.save(spec);
    }


    @Transactional
    public String generatePublicLink(UUID specId) {
        Specification spec = getById(specId);

        if (spec.getPublicLinkToken() == null) {
            spec.setPublicLinkToken(UUID.randomUUID().toString());
            specificationRepository.save(spec);
        }

        return spec.getPublicLinkToken();
    }

    @Transactional
    public void submitForReview(UUID specId, String submittedBy) {
        Specification spec = getById(specId);

        ValidationResultDto validationResult = validationService.validateSpecification(
                spec.getContent(), spec.getFormat());

        if (!validationResult.isValid()) {
            throw new ValidationException("Нельзя отправить на ревью: спецификация содержит ошибки",
                    validationResult.getErrors());
        }

        spec.setStatus(Specification.SpecificationStatus.PENDING_REVIEW);
        spec.setUpdatedBy(submittedBy);
        specificationRepository.save(spec);

        log.info("Спецификация {} отправлена на ревью пользователем {}", specId, submittedBy);
    }

    /**
     * Конвертация YAML в JSON
     */
    public String convertToJson(String yamlContent) {
        return validationService.convertFormat(
                yamlContent,
                Specification.ContentFormat.YAML,
                Specification.ContentFormat.JSON
        );
    }

    /**
     * Конвертация JSON в YAML
     */
    public String convertToYaml(String jsonContent) {
        return validationService.convertFormat(
                jsonContent,
                Specification.ContentFormat.JSON,
                Specification.ContentFormat.YAML
        );
    }

    private void saveVersionHistory(Specification spec) {
        SpecificationVersion version = SpecificationVersion.builder()
                .specification(spec)
                .version(spec.getVersionString())
                .content(spec.getContent())
                .format(spec.getFormat())
                .createdBy(spec.getUpdatedBy() != null ? spec.getUpdatedBy() : spec.getCreatedBy())
                .build();

        versionRepository.save(version);
    }

    private String getDefaultTemplate() {
        return """
            openapi: 3.0.3
            info:
              title: New API
              version: 1.0.0
              description: API Description
            servers:
              - url: https://api.example.com/v1
            paths: {}
            components:
              schemas: {}
            """;
    }

    @Transactional(readOnly = true)
    public List<Specification> getByTeamId(UUID teamId) {
        return specificationRepository.findByTeamIdOrderByUpdatedAtDesc(teamId);
    }

}
