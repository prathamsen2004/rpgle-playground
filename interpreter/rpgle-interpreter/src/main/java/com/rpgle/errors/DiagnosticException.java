package com.rpgle.errors;

public abstract class DiagnosticException extends java.lang.RuntimeException {

    private final DiagnosticCategory category;
    private final int line;
    private final int column;

    protected DiagnosticException(
        DiagnosticCategory category,
        String message,
        Throwable cause,
        int line,
        int column
    ) {
        super(message, cause);
        this.category = category;
        this.line = line;
        this.column = column;
    }

    public DiagnosticCategory getCategory() {
        return category;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public boolean hasSourceLocation() {
        return line > 0 && column > 0;
    }
}