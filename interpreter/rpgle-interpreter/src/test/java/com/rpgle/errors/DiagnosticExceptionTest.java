package com.rpgle.errors;

import com.rpgle.ast.Program;
import com.rpgle.lexer.Lexer;
import com.rpgle.parser.Parser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiagnosticExceptionTest {

    @Test
    void shouldReportLexicalCategoryAndSourceLocation() {
        LexicalException exception = assertThrows(
            LexicalException.class,
            () -> new Lexer("\n@").tokenize()
        );

        assertEquals(DiagnosticCategory.LEXICAL, exception.getCategory());
        assertEquals(2, exception.getLine());
        assertEquals(1, exception.getColumn());
        assertTrue(exception.hasSourceLocation());
    }

    @Test
    void shouldReportSyntaxCategoryAndSourceLocation() {
        ParseException exception = assertThrows(
            ParseException.class,
            () -> new Parser(
                new Lexer("AGE = 25").tokenize()
            ).parseProgram()
        );

        assertEquals(DiagnosticCategory.SYNTAX, exception.getCategory());
        assertTrue(exception.hasSourceLocation());
    }

    @Test
    void shouldReportRuntimeCategoryAndSourceLocation() {
        Program program = new Parser(
            new Lexer("DSPLY UNKNOWN;").tokenize()
        ).parseProgram();

        com.rpgle.runtime.RuntimeException exception = assertThrows(
            com.rpgle.runtime.RuntimeException.class,
            () -> new com.rpgle.runtime.Interpreter().execute(program)
        );

        assertEquals(DiagnosticCategory.RUNTIME, exception.getCategory());
        assertEquals(1, exception.getLine());
        assertEquals(1, exception.getColumn());
        assertTrue(exception.hasSourceLocation());
    }

    @Test
    void shouldReportTypeCategoryAndSourceLocation() {
        Program program = new Parser(
            new Lexer("""
                DCL-S NAME VARCHAR(5);
                NAME = 'TOOLONG';
                """).tokenize()
        ).parseProgram();

        TypeDiagnosticException exception = assertThrows(
            TypeDiagnosticException.class,
            () -> new com.rpgle.runtime.Interpreter().execute(program)
        );

        assertEquals(DiagnosticCategory.TYPE, exception.getCategory());
        assertTrue(exception.hasSourceLocation());
        assertEquals(2, exception.getLine());
    }

    @Test
    void shouldReportMissingSourceLocationWhenUnavailable() {
        com.rpgle.runtime.RuntimeException exception =
            new com.rpgle.runtime.RuntimeException("Runtime failure");

        assertEquals(DiagnosticCategory.RUNTIME, exception.getCategory());
        assertFalse(exception.hasSourceLocation());
    }
    @Test
    void shouldReportUnterminatedStringAsLexicalDiagnostic() {
        LexicalException exception = assertThrows(
            LexicalException.class,
            () -> new Lexer("'UNCLOSED").tokenize()
        );

        assertEquals(DiagnosticCategory.LEXICAL, exception.getCategory());
        assertEquals(1, exception.getLine());
        assertEquals(1, exception.getColumn());
        assertTrue(exception.hasSourceLocation());
    }

    @Test
    void shouldReportMissingBuiltInFunctionNameAsLexicalDiagnostic() {
        LexicalException exception = assertThrows(
            LexicalException.class,
            () -> new Lexer("%").tokenize()
        );

        assertEquals(DiagnosticCategory.LEXICAL, exception.getCategory());
        assertEquals(1, exception.getLine());
        assertEquals(1, exception.getColumn());
        assertTrue(exception.hasSourceLocation());
    }
}