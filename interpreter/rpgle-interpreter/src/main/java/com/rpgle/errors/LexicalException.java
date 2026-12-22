package com.rpgle.errors;

public class LexicalException extends DiagnosticException {

    public LexicalException(String message, int line, int column) {
        super(
            DiagnosticCategory.LEXICAL,
            message,
            null,
            line,
            column
        );
    }
}