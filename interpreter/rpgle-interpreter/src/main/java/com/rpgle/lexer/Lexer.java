
package com.rpgle.lexer;

import com.rpgle.token.Token;
import com.rpgle.token.TokenType;

import java.util.ArrayList;
import java.util.List;

public class Lexer {

    private final String source;
    private final List<Token> tokens = new ArrayList<>();

    private int start = 0;
    private int current = 0;
    private int line = 1;
    private int column = 1;
    private int startColumn = 1;

    public Lexer(String source) {
        this.source = source;
    }

    public List<Token> tokenize() {

        while (!isAtEnd()) {
            start = current;
            startColumn = column;
            scanToken();
        }

        tokens.add(new Token(TokenType.EOF, "", line, column));

        return tokens;
    }

    private void scanToken() {

        char c = advance();

        switch (c) {

            case ' ', '\r', '\t' -> {}

            case '\n' -> {
                line++;
                column = 1;
            }

            case '+' -> addToken(TokenType.PLUS);
            case '-' -> addToken(TokenType.MINUS);
            case '*' -> addToken(TokenType.MULTIPLY);
            case '/' -> addToken(TokenType.DIVIDE);

            case '(' -> addToken(TokenType.LEFT_PAREN);
            case ')' -> addToken(TokenType.RIGHT_PAREN);
            case ',' -> addToken(TokenType.COMMA);
            case ';' -> addToken(TokenType.SEMICOLON);
            case '=' -> addToken(TokenType.ASSIGN);

            case '\'' -> string();

            default -> {
                if (Character.isDigit(c)) {
                    number();
                } else if (Character.isLetter(c) || c == '_') {
                    identifier();
                } else {
                    throw new RuntimeException(
                        "Unexpected character '" + c +
                        "' at line " + line +
                        ", column " + startColumn
                    );
                }
            }
        }
    }

    private void string() {

        while (!isAtEnd() && peek() != '\'') {
            if (peek() == '\n') {
                line++;
                column = 0;
            }
            advance();
        }

        if (isAtEnd()) {
            throw new RuntimeException(
                "Unterminated string at line " + line
            );
        }

        advance();

        String value = source.substring(start + 1, current - 1);
        addToken(TokenType.STRING, value);
    }

    private void number() {

        while (Character.isDigit(peek())) {
            advance();
        }

        if (peek() == '.' && Character.isDigit(peekNext())) {
            advance();

            while (Character.isDigit(peek())) {
                advance();
            }

            addToken(TokenType.DECIMAL);
        } else {
            addToken(TokenType.INTEGER);
        }
    }

    private void identifier() {

        while (Character.isLetterOrDigit(peek()) || peek() == '_') {
            advance();
        }

        String text = source.substring(start, current);
        String keyword = text.toUpperCase();

        TokenType type = switch (keyword) {
            case "DCL-S" -> TokenType.DCL_S;
            case "VARCHAR" -> TokenType.VARCHAR;
            case "CHAR" -> TokenType.CHAR;
            case "INT" -> TokenType.INT;
            case "DSPLY" -> TokenType.DSPLY;
            case "IF" -> TokenType.IF;
            case "ELSE" -> TokenType.ELSE;
            case "ENDIF" -> TokenType.ENDIF;
            case "DOW" -> TokenType.DOW;
            case "ENDDO" -> TokenType.ENDDO;
            default -> TokenType.IDENTIFIER;
        };

        addToken(type);
    }

    private char advance() {
        char c = source.charAt(current++);
        column++;
        return c;
    }

    private char peek() {
        if (isAtEnd()) return '\0';
        return source.charAt(current);
    }

    private char peekNext() {
        if (current + 1 >= source.length()) return '\0';
        return source.charAt(current + 1);
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }

    private void addToken(TokenType type) {
        addToken(type, source.substring(start, current));
    }

    private void addToken(TokenType type, String lexeme) {
        tokens.add(new Token(type, lexeme, line, startColumn));
    }
}
