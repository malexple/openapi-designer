package com.company.openapi.service;

import com.company.openapi.model.dto.VersionChangeRequest;
import com.company.openapi.model.entity.Specification;
import org.springframework.stereotype.Service;

@Service
public class VersioningService {

    public void incrementVersion(Specification spec, VersionChangeRequest.VersionType versionType) {
        switch (versionType) {
            case MAJOR -> spec.incrementMajorVersion();
            case MINOR -> spec.incrementMinorVersion();
            case PATCH -> spec.incrementPatchVersion();
        }
    }

    /**
     * Определяет рекомендуемый тип изменения версии на основе diff
     */
    public VersionChangeRequest.VersionType suggestVersionType(String oldContent, String newContent) {
        // Упрощённая логика - в реальности нужен более сложный анализ
        if (hasBreakingChanges(oldContent, newContent)) {
            return VersionChangeRequest.VersionType.MAJOR;
        } else if (hasNewFeatures(oldContent, newContent)) {
            return VersionChangeRequest.VersionType.MINOR;
        }
        return VersionChangeRequest.VersionType.PATCH;
    }

    private boolean hasBreakingChanges(String oldContent, String newContent) {
        // Логика определения breaking changes
        // Например: удаление endpoint'ов, изменение обязательных полей
        return false;
    }

    private boolean hasNewFeatures(String oldContent, String newContent) {
        // Логика определения новых фич
        // Например: добавление новых endpoint'ов, схем
        return newContent.length() > oldContent.length();
    }
}
