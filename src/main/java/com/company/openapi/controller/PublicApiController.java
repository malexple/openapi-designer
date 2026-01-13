package com.company.openapi.controller;

import com.company.openapi.model.entity.Specification;
import com.company.openapi.service.SpecificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/public/specifications")
@RequiredArgsConstructor
public class PublicApiController {

    private final SpecificationService specificationService;

    /**
     * Публичный просмотр спецификации (Swagger UI стиль)
     */
    @GetMapping("/{token}")
    public String viewPublicSpec(@PathVariable String token, Model model) {
        Specification spec = specificationService.getByPublicLink(token);
        model.addAttribute("specification", spec);
        return "public/swagger-view";
    }

    /**
     * Скачивание спецификации в YAML
     */
    @GetMapping("/{token}/yaml")
    public ResponseEntity<String> downloadYaml(@PathVariable String token) {
        Specification spec = specificationService.getByPublicLink(token);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/x-yaml"));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(spec.getName() + ".yaml").build());

        return new ResponseEntity<>(spec.getContent(), headers, HttpStatus.OK);
    }

    /**
     * Скачивание спецификации в JSON
     */
    @GetMapping("/{token}/json")
    public ResponseEntity<String> downloadJson(@PathVariable String token) {
        Specification spec = specificationService.getByPublicLink(token);

        // Конвертируем если нужно
        String content = spec.getFormat() == Specification.ContentFormat.JSON
                ? spec.getContent()
                : specificationService.convertToJson(spec.getContent());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(spec.getName() + ".json").build());

        return new ResponseEntity<>(content, headers, HttpStatus.OK);
    }
}
