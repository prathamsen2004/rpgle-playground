package com.rpgle.backend.exception;

import com.rpgle.backend.dto.ExecuteResponse;
import com.rpgle.backend.dto.ExecutionDiagnostic;
import com.rpgle.errors.DiagnosticException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DiagnosticException.class)
    public ResponseEntity<ExecuteResponse> handleDiagnostic(
            DiagnosticException exception) {

        Integer line = exception.hasSourceLocation()
                ? exception.getLine()
                : null;

        Integer column = exception.hasSourceLocation()
                ? exception.getColumn()
                : null;

        ExecutionDiagnostic diagnostic = new ExecutionDiagnostic(
                exception.getCategory().name(),
                exception.getMessage(),
                line,
                column
        );

        ExecuteResponse response = new ExecuteResponse(
                false,
                List.of(),
                List.of(diagnostic),
                0
        );

        return ResponseEntity.unprocessableEntity().body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExecuteResponse> handleValidation(
            MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Invalid request.");

        return badRequest(message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExecuteResponse> handleUnreadableRequest(
            HttpMessageNotReadableException exception) {

        return badRequest("Invalid JSON request body.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ExecuteResponse> handleIllegalArgument(
            IllegalArgumentException exception) {

        return badRequest(exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExecuteResponse> handleUnexpected(
            Exception exception) {

        ExecutionDiagnostic diagnostic = new ExecutionDiagnostic(
                "INTERNAL",
                "An unexpected server error occurred.",
                null,
                null
        );

        ExecuteResponse response = new ExecuteResponse(
                false,
                List.of(),
                List.of(diagnostic),
                0
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    private ResponseEntity<ExecuteResponse> badRequest(String message) {

        ExecutionDiagnostic diagnostic = new ExecutionDiagnostic(
                "VALIDATION",
                message,
                null,
                null
        );

        ExecuteResponse response = new ExecuteResponse(
                false,
                List.of(),
                List.of(diagnostic),
                0
        );

        return ResponseEntity.badRequest().body(response);
    }
}