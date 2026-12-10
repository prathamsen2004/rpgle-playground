
package com.rpgle.token;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenTest {

    @Test
    void shouldStoreStartAndEndPositions() {
        Token token = new Token(
                TokenType.IDENTIFIER,
                "CUSTOMER",
                2, 5,
                2, 13
        );

        assertEquals(2, token.getLine());
        assertEquals(5, token.getColumn());
        assertEquals(2, token.getEndLine());
        assertEquals(13, token.getEndColumn());
    }

    @Test
    void shouldSupportMultiLinePositions() {
        Token token = new Token(
                TokenType.STRING,
                "Hello\nWorld",
                1, 7,
                2, 7
        );

        assertEquals(1, token.getLine());
        assertEquals(7, token.getColumn());
        assertEquals(2, token.getEndLine());
        assertEquals(7, token.getEndColumn());
    }

    @Test
    void shouldSupportBackwardCompatibleConstructor() {
        Token token = new Token(
                TokenType.INTEGER,
                "100",
                3, 4
        );

        assertEquals(3, token.getLine());
        assertEquals(4, token.getColumn());
        assertEquals(3, token.getEndLine());
        assertEquals(4, token.getEndColumn());
    }

    @Test
    void shouldReturnCorrectTokenTypeAndLexeme() {
        Token token = new Token(
                TokenType.IDENTIFIER,
                "TOTAL",
                1, 1,
                1, 6
        );

        assertEquals(TokenType.IDENTIFIER, token.getType());
        assertEquals("TOTAL", token.getLexeme());
    }
}
