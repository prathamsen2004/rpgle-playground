package com.rpgle.backend.controller;

import com.rpgle.backend.dto.ExecuteRequest;
import com.rpgle.backend.dto.ExecuteResponse;
import com.rpgle.backend.service.RpgExecutionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ExecutionController {

    private final RpgExecutionService executionService;

    public ExecutionController(RpgExecutionService executionService) {
        this.executionService = executionService;
    }

    @PostMapping("/execute")
    public ResponseEntity<ExecuteResponse> execute(
            @Valid @RequestBody ExecuteRequest request) {

        long startTime = System.nanoTime();

        List<String> output =
                executionService.execute(request.source());

        long executionTimeMs =
                (System.nanoTime() - startTime) / 1_000_000;

        ExecuteResponse response = new ExecuteResponse(
                true,
                output,
                List.of(),
                executionTimeMs
        );

        return ResponseEntity.ok(response);
    }
}