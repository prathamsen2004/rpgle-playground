package com.rpgle.backend.dto;

import java.util.List;

public record ExecuteResponse(
        boolean success,
        List<String> output,
        List<ExecutionDiagnostic> diagnostics,
        long executionTimeMs
) {
}