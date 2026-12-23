

package com.rpgle.lexer;

import com.rpgle.errors.LexicalException;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Lexer {

    private final String source;
    private final List<Token> tokens = new ArrayList<>();

    private int start = 0;
    private int current = 0;

    private int line = 1;
    private int column = 1;

    private int startLine = 1;
    private int startColumn = 1;

    private boolean tokenized = false;

    public Lexer(String source) {
        if (source == null) {
            throw new IllegalArgumentException(
                "Source cannot be null."
            );
        }

        this.source = source;
    }

    public List<Token> tokenize() {

        if (tokenized) {
            return List.copyOf(tokens);
        }

        while (!isAtEnd()) {
            start = current;
            startLine = line;
            startColumn = column;

            scanToken();
        }

        tokens.add(new Token(
            TokenType.EOF,
            "",
            line,
            column,
            line,
            column
        ));

        tokenized = true;

        return List.copyOf(tokens);
    }

    private void scanToken() {

        char c = advance();

        // Recognize **FREE source directive.
        if (c == '*' && isFreeDirective()) {
            skipToEndOfLine();
            return;
        }

        switch (c) {

            case ' ', '\r', '\t' -> {
                // Ignore whitespace.
            }

            case '\n' -> {
                line++;
                column = 1;
            }

            // Arithmetic operators
            case '+' -> addToken(TokenType.PLUS);
            case '-' -> addToken(TokenType.MINUS);
            case '*' -> star();

            case '/' -> {
                if (match('/')) {
                    skipToEndOfLine();
                } else {
                    addToken(TokenType.DIVIDE);
                }
            }

            // Comparison operators
            case '>' -> {
                if (match('=')) {
                    addToken(TokenType.GREATER_THAN_OR_EQUAL);
                } else {
                    addToken(TokenType.GREATER_THAN);
                }
            }

            case '<' -> {
                if (match('=')) {
                    addToken(TokenType.LESS_THAN_OR_EQUAL);
                } else if (match('>')) {
                    addToken(TokenType.NOT_EQUAL);
                } else {
                    addToken(TokenType.LESS_THAN);
                }
            }

            // Assignment operator
            case '=' -> addToken(TokenType.ASSIGN);

            // Parentheses and separators
            case '(' -> addToken(TokenType.LEFT_PAREN);
            case ')' -> addToken(TokenType.RIGHT_PAREN);
            case ',' -> addToken(TokenType.COMMA);
            case ':' -> addToken(TokenType.COLON);
            case ';' -> addToken(TokenType.SEMICOLON);

            case '%' -> builtInFunction();

            case '\'' -> string();

            default -> {
                if (Character.isDigit(c)) {
                    number();
                } else if (Character.isLetter(c) || c == '_') {
                    identifier();
                } else {
                    throw new LexicalException(
                        "Unexpected character '" + c +
                        "' at line " + startLine +
                        ", column " + startColumn,
                        startLine,
                        startColumn
                    );
                }
            }
        }
    }

    private void star() {
        String[] indicators = {"INLR", "ON", "OFF"};
        TokenType[] types = {
            TokenType.INLR,
            TokenType.ON,
            TokenType.OFF
        };

        for (int i = 0; i < indicators.length; i++) {
            String indicator = indicators[i];

            if (source.regionMatches(
                    true, current, indicator, 0, indicator.length())
                    && isIdentifierBoundary(current + indicator.length())) {

                for (int j = 0; j < indicator.length(); j++) {
                    advance();
                }

                addToken(types[i]);
                return;
            }
        }

        addToken(TokenType.MULTIPLY);
    }
    private void builtInFunction() {

        while (Character.isLetterOrDigit(peek()) || peek() == '_') {
            advance();
        }

        if (current == start + 1) {
            throw new LexicalException(
                "Expected built-in function name after '%' at line "
                    + startLine + ", column " + startColumn,
                        startLine,
                        startColumn
                    );
        }

        addToken(
            TokenType.BUILT_IN_FUNCTION,
            source.substring(start, current).toUpperCase(Locale.ROOT)
        );
    }
    private boolean isFreeDirective() {

        int lineStart =
            source.lastIndexOf('\n', start - 1) + 1;

        int lineEnd = source.indexOf('\n', start);

        if (lineEnd == -1) {
            lineEnd = source.length();
        }

        String currentLine =
            source.substring(lineStart, lineEnd).trim();

        return currentLine.equalsIgnoreCase("**FREE");
    }

    private void skipToEndOfLine() {

        while (!isAtEnd() && peek() != '\n') {
            advance();
        }
    }


private void string() {

    while (!isAtEnd()) {

        if (peek() == '\'') {

            // Doubled apostrophe represents one literal apostrophe.
            if (peekNext() == '\'') {
                advance();
                advance();
                continue;
            }

            // Closing quote.
            break;
        }

        if (peek() == '\n') {
            advance();
            line++;
            column = 1;
        } else {
            advance();
        }
    }

    if (isAtEnd()) {
        throw new LexicalException(
            "Unterminated string at line " + startLine +
            ", column " + startColumn,
                        startLine,
                        startColumn
                    );
    }

    advance();

    String value =
        source.substring(start + 1, current - 1)
              .replace("''", "'");

    addToken(TokenType.STRING, value);
}


    private void number() {

        while (Character.isDigit(peek())) {
            advance();
        }

        if (peek() == '.' &&
                Character.isDigit(peekNext())) {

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

        while (Character.isLetterOrDigit(peek())
                || peek() == '_') {
            advance();
        }

        String text = source.substring(start, current);

        if (tryCompoundKeyword(text)) {
            return;
        }

        String keyword = text.toUpperCase(Locale.ROOT);

        TokenType type = switch (keyword) {

            case "VARCHAR" -> TokenType.VARCHAR;
            case "CHAR" -> TokenType.CHAR;
            case "INT" -> TokenType.INT;
            case "PACKED" -> TokenType.PACKED;
            case "ZONED" -> TokenType.ZONED;
            case "INZ" -> TokenType.INZ;

            case "DSPLY" -> TokenType.DSPLY;

            case "IF" -> TokenType.IF;
            case "ELSE" -> TokenType.ELSE;
            case "ENDIF" -> TokenType.ENDIF;

            case "DOW" -> TokenType.DOW;
            case "ENDDO" -> TokenType.ENDDO;

            case "AND" -> TokenType.AND;
            case "OR" -> TokenType.OR;
            case "NOT" -> TokenType.NOT;

            case "RETURN" -> TokenType.RETURN;
            default -> TokenType.IDENTIFIER;
        };

        addToken(type);
    }

    private boolean isIdentifierBoundary(int index) {

        if (index >= source.length()) {
            return true;
        }

        char c = source.charAt(index);

        return !Character.isLetterOrDigit(c) && c != '_';
    }

    private boolean tryCompoundKeyword(String text) {

        String keyword = text.toUpperCase(Locale.ROOT);

        String[] suffixes;
        TokenType[] types;

        switch (keyword) {
            case "DCL" -> {
                suffixes = new String[] {"-PROC", "-PI", "-S"};
                types = new TokenType[] {
                    TokenType.DCL_PROC,
                    TokenType.DCL_PI,
                    TokenType.DCL_S
                };
            }
            case "END" -> {
                suffixes = new String[] {"-PROC", "-PI"};
                types = new TokenType[] {
                    TokenType.END_PROC,
                    TokenType.END_PI
                };
            }
            default -> {
                return false;
            }
        }

        for (int i = 0; i < suffixes.length; i++) {
            String suffix = suffixes[i];

            if (source.regionMatches(
                    true, current, suffix, 0, suffix.length())
                    && isIdentifierBoundary(current + suffix.length())) {

                for (int j = 0; j < suffix.length(); j++) {
                    advance();
                }

                addToken(types[i]);
                return true;
            }
        }

        return false;
    }

    private boolean match(char expected) {

        if (isAtEnd() || source.charAt(current) != expected) {
            return false;
        }

        advance();
        return true;
    }

    private char advance() {

        char c = source.charAt(current++);

        column++;

        return c;
    }

    private char peek() {

        if (isAtEnd()) {
            return '\0';
        }

        return source.charAt(current);
    }

    private char peekNext() {

        if (current + 1 >= source.length()) {
            return '\0';
        }

        return source.charAt(current + 1);
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }

    private void addToken(TokenType type) {
        addToken(type, source.substring(start, current));
    }

    private void addToken(TokenType type, String lexeme) {

        tokens.add(new Token(
            type,
            lexeme,
            startLine,
            startColumn,
            line,
            column
        ));
    }
}
