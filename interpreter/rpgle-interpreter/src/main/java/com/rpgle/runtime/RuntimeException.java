package com.rpgle.runtime;

import com.rpgle.errors.DiagnosticCategory;
import com.rpgle.errors.DiagnosticException;
import com.rpgle.token.Token;

public class RuntimeException extends DiagnosticException {

    public RuntimeException(String message) {
        this(message, null, -1, -1);
    }

    public RuntimeException(String message, Throwable cause) {
        this(message, cause, -1, -1);
    }

    public RuntimeException(String message, Throwable cause, Token token) {
        this(
            message,
            cause,
            token == null ? -1 : token.getLine(),
            token == null ? -1 : token.getColumn()
        );
    }

    protected RuntimeException(
            DiagnosticCategory category,
            String message,
            Throwable cause,
            Token token) {
        this(
            category,
            message,
            cause,
            token == null ? -1 : token.getLine(),
            token == null ? -1 : token.getColumn()
        );
    }

    private RuntimeException(
            String message,
            Throwable cause,
            int line,
            int column) {
        this(
            DiagnosticCategory.RUNTIME,
            message,
            cause,
            line,
            column
        );
    }

    private RuntimeException(
            DiagnosticCategory category,
            String message,
            Throwable cause,
            int line,
            int column) {
        super(
            category,
            line > 0 && column > 0
                ? message + " at line " + line + ", column " + column + "."
                : message,
            cause,
            line,
            column
        );
    }
}