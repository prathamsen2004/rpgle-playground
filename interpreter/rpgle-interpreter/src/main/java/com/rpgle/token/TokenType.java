
package com.rpgle.token;

public enum TokenType {

    // Special
    EOF,

    // Literals
    IDENTIFIER,
    BUILT_IN_FUNCTION,
    INTEGER,
    DECIMAL,
    STRING,

    // Keywords
    FREE,
    DCL_S,
    DCL_PROC,
    END_PROC,
    DCL_PI,
    END_PI,
    RETURN,
    INLR,
    ON,
    OFF,
    VARCHAR,
    CHAR,
    INT,
    PACKED,
    ZONED,
    INZ,
    DSPLY,
    IF,
    ELSE,
    ENDIF,
    DOW,
    ENDDO,
    AND,
    OR,
    NOT,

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
    GREATER_THAN_OR_EQUAL,
    LESS_THAN_OR_EQUAL,

    // Punctuation
    LEFT_PAREN,
    RIGHT_PAREN,
    COMMA,
    COLON,
    SEMICOLON
}
