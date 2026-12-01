
package com.rpgle.lexer;

import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LexerTest {

    @Test
    void shouldRecognizeInteger() {
        Lexer lexer = new Lexer("123");

        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.INTEGER, tokens.get(0).getType());
        assertEquals("123", tokens.get(0).getLexeme());
    }

    @Test
    void shouldRecognizeDecimal() {
        Lexer lexer = new Lexer("12.50");

        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.DECIMAL, tokens.get(0).getType());
        assertEquals("12.50", tokens.get(0).getLexeme());
    }

    @Test
    void shouldRecognizeString() {
        Lexer lexer = new Lexer("'Pratham'");

        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.STRING, tokens.get(0).getType());
        assertEquals("Pratham", tokens.get(0).getLexeme());
    }

    @Test
    void shouldRecognizeIdentifier() {
        Lexer lexer = new Lexer("CUSTOMER");

        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.IDENTIFIER, tokens.get(0).getType());
        assertEquals("CUSTOMER", tokens.get(0).getLexeme());
    }

    @Test
    void shouldRecognizeAssignmentOperator() {
        Lexer lexer = new Lexer("=");

        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.ASSIGN, tokens.get(0).getType());
    }

    @Test
    void shouldAlwaysEndWithEof() {
        Lexer lexer = new Lexer("123");

        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.EOF,
                tokens.get(tokens.size() - 1).getType());
    }
}
