
package com.rpgle.lexer;

import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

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


@Test
void shouldIgnoreFreeFormatDirective() {
    Lexer lexer = new Lexer("**FREE\nDSPLY 'Hello';");

    List<Token> tokens = lexer.tokenize();

    assertEquals(TokenType.DSPLY, tokens.get(0).getType());
    assertEquals(TokenType.STRING, tokens.get(1).getType());
    assertEquals(TokenType.SEMICOLON, tokens.get(2).getType());
}

@Test
void shouldRecognizeDclSAsSingleKeyword() {
    Lexer lexer = new Lexer("DCL-S NAME VARCHAR(30);");

    List<Token> tokens = lexer.tokenize();

    assertEquals(TokenType.DCL_S, tokens.get(0).getType());
    assertEquals("DCL-S", tokens.get(0).getLexeme());
}

@Test
void shouldPreserveMinusOperator() {
    Lexer lexer = new Lexer("A - B");

    List<Token> tokens = lexer.tokenize();

    assertEquals(TokenType.IDENTIFIER, tokens.get(0).getType());
    assertEquals(TokenType.MINUS, tokens.get(1).getType());
    assertEquals(TokenType.IDENTIFIER, tokens.get(2).getType());
}

@Test
void shouldReturnSameTokensWhenTokenizedTwice() {
    Lexer lexer = new Lexer("DSPLY 'Hello';");

    List<Token> first = lexer.tokenize();
    List<Token> second = lexer.tokenize();

    assertEquals(first.size(), second.size());
    assertEquals(first, second);
}

}
