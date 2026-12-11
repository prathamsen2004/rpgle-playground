
package com.rpgle.parser;

import com.rpgle.ast.Program;
import com.rpgle.ast.expression.BinaryExpression;
import com.rpgle.ast.expression.Expression;
import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.ast.expression.UnaryExpression;
import com.rpgle.ast.expression.VariableExpression;
import com.rpgle.ast.statement.AssignmentStatement;
import com.rpgle.ast.statement.Statement;
import com.rpgle.ast.statement.VariableDeclarationStatement;
import com.rpgle.errors.ParseException;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = List.copyOf(
            Objects.requireNonNull(tokens, "Tokens cannot be null.")
        );

        if (this.tokens.isEmpty()
                || this.tokens.get(this.tokens.size() - 1).getType() != TokenType.EOF) {
            throw new IllegalArgumentException(
                "Token list must end with an EOF token."
            );
        }
    }

    public Program parseProgram() {
        List<Statement> statements = new ArrayList<>();

        while (!isAtEnd()) {
            statements.add(declarationOrStatement());
        }

        return new Program(statements);
    }

    private Statement declarationOrStatement() {
        if (match(TokenType.DCL_S)) {
            return variableDeclaration();
        }

        return assignmentStatement();
    }

    private Statement variableDeclaration() {
        Token name = consume(
            TokenType.IDENTIFIER,
            "Expected variable name after DCL-S."
        );

        Token dataType = consumeDataType();

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after variable declaration."
        );

        return new VariableDeclarationStatement(
            name, dataType, Optional.empty()
        );
    }

    private Token consumeDataType() {
        if (match(TokenType.INT, TokenType.CHAR, TokenType.VARCHAR)) {
            return previous();
        }

        throw error(peek(), "Expected a supported data type.");
    }

    private Statement assignmentStatement() {
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name.");

        consume(TokenType.ASSIGN, "Expected '=' after variable name.");

        Expression value = expression();

        consume(TokenType.SEMICOLON, "Expected ';' after assignment.");

        return new AssignmentStatement(
            new VariableExpression(name.getLexeme()), value
        );
    }

    private Expression expression() {
        return term();
    }

    private Expression term() {
        Expression expression = factor();

        while (match(TokenType.PLUS, TokenType.MINUS)) {
            Token operator = previous();
            Expression right = factor();

            expression = new BinaryExpression(expression, operator, right);
        }

        return expression;
    }

    private Expression factor() {
        Expression expression = unary();

        while (match(TokenType.MULTIPLY, TokenType.DIVIDE)) {
            Token operator = previous();
            Expression right = unary();

            expression = new BinaryExpression(expression, operator, right);
        }

        return expression;
    }

    private Expression unary() {
        if (match(TokenType.MINUS, TokenType.PLUS)) {
            Token operator = previous();
            Expression right = unary();

            return new UnaryExpression(operator, right);
        }

        return primary();
    }

    private Expression primary() {
        if (match(TokenType.INTEGER)) {
            return new LiteralExpression(
                Integer.parseInt(previous().getLexeme())
            );
        }

        if (match(TokenType.DECIMAL)) {
            return new LiteralExpression(
                Double.parseDouble(previous().getLexeme())
            );
        }

        if (match(TokenType.STRING)) {
            String value = previous().getLexeme();

            return new LiteralExpression(
                value.substring(1, value.length() - 1)
            );
        }

        if (match(TokenType.IDENTIFIER)) {
            return new VariableExpression(previous().getLexeme());
        }

        if (match(TokenType.LEFT_PAREN)) {
            Expression expression = expression();

            consume(
                TokenType.RIGHT_PAREN,
                "Expected ')' after expression."
            );

            return expression;
        }

        throw error(peek(), "Expected an expression.");
    }

    private boolean isAtEnd() {
        return peek().getType() == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private Token advance() {
        if (!isAtEnd()) {
            current++;
        }

        return previous();
    }

    private boolean check(TokenType type) {
        return !isAtEnd() && peek().getType() == type;
    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }

        return false;
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) {
            return advance();
        }

        throw error(peek(), message);
    }

    private ParseException error(Token token, String message) {
        return new ParseException(
            message, token.getLine(), token.getColumn()
        );
    }
}
