package com.rpgle.errors;

/**
 * Represents a syntax error encountered while parsing RPGLE source code.
 */
public class ParseException extends DiagnosticException {

    public ParseException(String message, int line, int column) {
        super(
            DiagnosticCategory.SYNTAX,
            message + " at line " + line + ", column " + column + ".",
            null,
            line,
            column
        );
    }
}