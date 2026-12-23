
package com.rpgle.lexer;

import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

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

        assertEquals(
            TokenType.EOF,
            tokens.get(tokens.size() - 1).getType()
        );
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

    @Test
    void shouldTrackTokenStartAndEndPositions() {
        Lexer lexer = new Lexer("DSPLY 'Hi';");
        List<Token> tokens = lexer.tokenize();

        assertEquals(1, tokens.get(0).getLine());
        assertEquals(1, tokens.get(0).getColumn());
        assertEquals(1, tokens.get(0).getEndLine());
        assertEquals(6, tokens.get(0).getEndColumn());

        assertEquals(7, tokens.get(1).getColumn());
        assertEquals(11, tokens.get(1).getEndColumn());

        assertEquals(11, tokens.get(2).getColumn());
        assertEquals(12, tokens.get(2).getEndColumn());
    }

    @Test
    void shouldTrackPositionsAcrossMultipleLines() {
        Lexer lexer = new Lexer("'A\nB'");
        List<Token> tokens = lexer.tokenize();

        Token stringToken = tokens.get(0);

        assertEquals(1, stringToken.getLine());
        assertEquals(1, stringToken.getColumn());
        assertEquals(2, stringToken.getEndLine());
        assertEquals(3, stringToken.getEndColumn());
    }

    @Test
    void shouldTokenizeGreaterThanOperator() {
        Lexer lexer = new Lexer("A > B");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.GREATER_THAN, tokens.get(1).getType());
    }

    @Test
    void shouldTokenizeLessThanOperator() {
        Lexer lexer = new Lexer("A < B");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.LESS_THAN, tokens.get(1).getType());
    }

    @Test
    void shouldTokenizeGreaterThanOrEqualOperator() {
        Lexer lexer = new Lexer("A >= B");
        List<Token> tokens = lexer.tokenize();

        assertEquals(
            TokenType.GREATER_THAN_OR_EQUAL,
            tokens.get(1).getType()
        );
    }

    @Test
    void shouldTokenizeLessThanOrEqualOperator() {
        Lexer lexer = new Lexer("A <= B");
        List<Token> tokens = lexer.tokenize();

        assertEquals(
            TokenType.LESS_THAN_OR_EQUAL,
            tokens.get(1).getType()
        );
    }

    @Test
    void shouldTokenizeNotEqualOperator() {
        Lexer lexer = new Lexer("A <> B");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.IDENTIFIER, tokens.get(0).getType());
        assertEquals(TokenType.NOT_EQUAL, tokens.get(1).getType());
        assertEquals(TokenType.IDENTIFIER, tokens.get(2).getType());
    }

    // New tests

    @Test
    void shouldRecognizePackedZonedAndInzKeywords() {
        Lexer lexer = new Lexer("PACKED ZONED INZ");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.PACKED, tokens.get(0).getType());
        assertEquals(TokenType.ZONED, tokens.get(1).getType());
        assertEquals(TokenType.INZ, tokens.get(2).getType());
    }

    @Test
    void shouldRecognizeColon() {
        Lexer lexer = new Lexer("9:2");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.INTEGER, tokens.get(0).getType());
        assertEquals(TokenType.COLON, tokens.get(1).getType());
        assertEquals(TokenType.INTEGER, tokens.get(2).getType());
    }

    @Test
    void shouldIgnoreSingleLineComments() {
        Lexer lexer = new Lexer(
            "DSPLY 'Hello'; // this is a comment\nDSPLY 'World';"
        );

        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.DSPLY, tokens.get(0).getType());
        assertEquals(TokenType.STRING, tokens.get(1).getType());
        assertEquals(TokenType.SEMICOLON, tokens.get(2).getType());

        assertEquals(TokenType.DSPLY, tokens.get(3).getType());
        assertEquals(TokenType.STRING, tokens.get(4).getType());
        assertEquals(TokenType.SEMICOLON, tokens.get(5).getType());
    }

    @Test
    void shouldRecognizeEscapedApostropheInString() {
        Lexer lexer = new Lexer("'DON''T'");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.STRING, tokens.get(0).getType());
        assertEquals("DON'T", tokens.get(0).getLexeme());
    }

    @Test
    void shouldPreserveDivisionOperator() {
        Lexer lexer = new Lexer("A / B");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.IDENTIFIER, tokens.get(0).getType());
        assertEquals(TokenType.DIVIDE, tokens.get(1).getType());
        assertEquals(TokenType.IDENTIFIER, tokens.get(2).getType());
    }

    @Test
    void shouldRecognizeProcedureKeywords() {
        Lexer lexer = new Lexer(
            "DCL-PROC END-PROC DCL-PI END-PI RETURN"
        );

        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.DCL_PROC, tokens.get(0).getType());
        assertEquals(TokenType.END_PROC, tokens.get(1).getType());
        assertEquals(TokenType.DCL_PI, tokens.get(2).getType());
        assertEquals(TokenType.END_PI, tokens.get(3).getType());
        assertEquals(TokenType.RETURN, tokens.get(4).getType());
        assertEquals(TokenType.EOF, tokens.get(5).getType());
    }

    @Test
    void shouldRecognizeProcedureKeywordsCaseInsensitivelyAndRespectBoundaries() {
        Lexer lexer = new Lexer(
            "dcl-proc end-proc dcl-pi end-pi return DCL-PROCEDURE"
        );

        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.DCL_PROC, tokens.get(0).getType());
        assertEquals(TokenType.END_PROC, tokens.get(1).getType());
        assertEquals(TokenType.DCL_PI, tokens.get(2).getType());
        assertEquals(TokenType.END_PI, tokens.get(3).getType());
        assertEquals(TokenType.RETURN, tokens.get(4).getType());

        assertEquals(TokenType.IDENTIFIER, tokens.get(5).getType());
        assertEquals(TokenType.MINUS, tokens.get(6).getType());
        assertEquals(TokenType.IDENTIFIER, tokens.get(7).getType());
    }

    @Test
    void shouldRecognizeBuiltInFunction() {
        Lexer lexer = new Lexer("%LEN('HELLO')");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.BUILT_IN_FUNCTION, tokens.get(0).getType());
        assertEquals("%LEN", tokens.get(0).getLexeme());
        assertEquals(TokenType.LEFT_PAREN, tokens.get(1).getType());
        assertEquals(TokenType.STRING, tokens.get(2).getType());
    }

    @Test
    void shouldRecognizeBuiltInFunctionCaseInsensitively() {
        Lexer lexer = new Lexer("%trim(' HELLO ')");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.BUILT_IN_FUNCTION, tokens.get(0).getType());
        assertEquals("%TRIM", tokens.get(0).getLexeme());
    }

    @Test
    void shouldRecognizeMultipleBuiltInFunctions() {
        Lexer lexer = new Lexer("%LEN('ABC') + %TRIM(' XYZ ')");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.BUILT_IN_FUNCTION, tokens.get(0).getType());
        assertEquals("%LEN", tokens.get(0).getLexeme());

        assertEquals(TokenType.PLUS, tokens.get(4).getType());

        assertEquals(TokenType.BUILT_IN_FUNCTION, tokens.get(5).getType());
        assertEquals("%TRIM", tokens.get(5).getLexeme());
    }
    @Test
    void shouldRecognizeInlrIndicator() {
        List<Token> tokens = new Lexer("*INLR = *ON;").tokenize();

        assertEquals(TokenType.INLR, tokens.get(0).getType());
        assertEquals(TokenType.ASSIGN, tokens.get(1).getType());
        assertEquals(TokenType.ON, tokens.get(2).getType());
        assertEquals(TokenType.SEMICOLON, tokens.get(3).getType());
    }

    @Test
    void shouldRecognizeOffIndicator() {
        List<Token> tokens = new Lexer("*OFF").tokenize();

        assertEquals(TokenType.OFF, tokens.get(0).getType());
    }

    @Test
    void shouldPreserveMultiplicationOperator() {
        List<Token> tokens = new Lexer("A * B").tokenize();

        assertEquals(TokenType.MULTIPLY, tokens.get(1).getType());
    }

    @Test
    void shouldRecognizeIndicatorsCaseInsensitively() {
        List<Token> tokens = new Lexer("*inlr = *on;").tokenize();

        assertEquals(TokenType.INLR, tokens.get(0).getType());
        assertEquals(TokenType.ON, tokens.get(2).getType());
    }
}