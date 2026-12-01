package com.rpgle.token;

public enum TokenType {

    // Special
    EOF,

    // Literals
    IDENTIFIER,
    INTEGER,
    DECIMAL,
    STRING,

    // Keywords
    FREE,
    DCL_S,
    VARCHAR,
    CHAR,
    INT,
    DSPLY,
    IF,
    ELSE,
    ENDIF,
    DOW,
    ENDDO,

    // Operators
    PLUS,
    MINUS,
    MULTIPLY,
    DIVIDE,
    ASSIGN,
    EQUAL,
    NOT_EQUAL,
    GREATER_THAN,
    LESS_THAN,

    // Punctuation
    LEFT_PAREN,
    RIGHT_PAREN,
    COMMA,
    SEMICOLON
}