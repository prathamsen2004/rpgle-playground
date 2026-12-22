package com.rpgle.backend.dto;

public record ExecutionDiagnostic(
        String category,
        String message,
        Integer line,
        Integer column
) {
}