package com.rpgle.errors;

import com.rpgle.runtime.RuntimeException;
import com.rpgle.token.Token;

public class TypeDiagnosticException extends RuntimeException {

    public TypeDiagnosticException(
            String message,
            Throwable cause,
            Token token) {
        super(
            DiagnosticCategory.TYPE,
            message,
            cause,
            token
        );
    }
}