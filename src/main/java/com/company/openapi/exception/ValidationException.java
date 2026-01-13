package com.company.openapi.exception;

import com.company.openapi.model.dto.ValidationResultDto;
import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {

    private final List<ValidationResultDto.ValidationMessage> errors;

    public ValidationException(String message, List<ValidationResultDto.ValidationMessage> errors) {
        super(message);
        this.errors = errors;
    }

    public ValidationException(String message) {
        super(message);
        this.errors = List.of();
    }
}
