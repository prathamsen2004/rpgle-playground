
package com.rpgle.parser;

import com.rpgle.ast.Program;
import com.rpgle.ast.ProcedureDeclaration;
import com.rpgle.ast.ProcedureParameter;
import com.rpgle.ast.expression.BinaryExpression;
import com.rpgle.ast.expression.Expression;
import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.ast.expression.ProcedureCallExpression;
import com.rpgle.ast.expression.BuiltInFunctionExpression;
import com.rpgle.ast.expression.UnaryExpression;
import com.rpgle.ast.expression.VariableExpression;
import com.rpgle.ast.statement.AssignmentStatement;
import com.rpgle.ast.statement.DisplayStatement;
import com.rpgle.ast.statement.DataTypeDescriptor;
import com.rpgle.ast.statement.DoWhileStatement;
import com.rpgle.ast.statement.IfStatement;
import com.rpgle.ast.statement.ProcedureCallStatement;
import com.rpgle.ast.statement.ProgramEndStatement;
import com.rpgle.ast.statement.ReturnStatement;
import com.rpgle.ast.statement.Statement;
import com.rpgle.ast.statement.VariableDeclarationStatement;
import com.rpgle.errors.ParseException;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Parser {

    private final List<Token> tokens;
    private int current = 0;
    private boolean insideProcedure = false;
    private record ProcedureInterface(
            List<ProcedureParameter> parameters,
            DataTypeDescriptor returnType) {}

    public Parser(List<Token> tokens) {
        this.tokens = List.copyOf(
            Objects.requireNonNull(tokens, "Tokens cannot be null.")
        );

        if (this.tokens.isEmpty()
                || this.tokens.get(this.tokens.size() - 1).getType()
                != TokenType.EOF) {

            throw new IllegalArgumentException(
                "Token list must end with an EOF token."
            );
        }
    }

    public Program parseProgram() {
        List<Statement> statements = new ArrayList<>();
        List<ProcedureDeclaration> procedures = new ArrayList<>();

        while (!isAtEnd()) {
            if (match(TokenType.DCL_PROC)) {
                procedures.add(procedureDeclaration());
            } else {
                statements.add(declarationOrStatement());
            }
        }

        return new Program(statements, procedures);
    }

    private ProcedureDeclaration procedureDeclaration() {
        Token name = consume(
            TokenType.IDENTIFIER,
            "Expected procedure name after DCL-PROC."
        );

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after procedure declaration."
        );

        List<ProcedureParameter> parameters = new ArrayList<>();
        DataTypeDescriptor returnType = null;

        if (match(TokenType.DCL_PI)) {
            ProcedureInterface procedureInterface =
                procedureParameterInterface(name);

            parameters = procedureInterface.parameters();
            returnType = procedureInterface.returnType();
        }

        boolean previousContext = insideProcedure;
        List<Statement> body;

        try {
            insideProcedure = true;
            body = parseStatementsUntil(TokenType.END_PROC);
        } finally {
            insideProcedure = previousContext;
        }

        consume(
            TokenType.END_PROC,
            "Expected END-PROC to close procedure."
        );

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after END-PROC."
        );

        return new ProcedureDeclaration(
            name.getLexeme(),
            parameters,
            returnType,
            body
        );
    }

    private ProcedureInterface procedureParameterInterface(
            Token procedureName) {

        Token interfaceName = consume(
            TokenType.IDENTIFIER,
            "Expected procedure name after DCL-PI."
        );

        if (!interfaceName.getLexeme().equalsIgnoreCase(
                procedureName.getLexeme())) {
            throw error(
                interfaceName,
                "DCL-PI name must match the procedure name."
            );
        }

        DataTypeDescriptor returnType = null;

        if (!check(TokenType.SEMICOLON)) {
            Token dataType = consumeDataType();
            returnType = parseDataTypeDescriptor(dataType);
        }

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after DCL-PI name or return type."
        );

        List<ProcedureParameter> parameters = new ArrayList<>();

        while (!check(TokenType.END_PI)) {
            if (isAtEnd() || check(TokenType.END_PROC)) {
                throw error(
                    peek(),
                    "Expected END-PI to close parameter interface."
                );
            }

            Token parameterName = consume(
                TokenType.IDENTIFIER,
                "Expected parameter name in DCL-PI."
            );

            Token dataType = consumeDataType();
            DataTypeDescriptor descriptor =
                parseDataTypeDescriptor(dataType);

            consume(
                TokenType.SEMICOLON,
                "Expected ';' after parameter declaration."
            );

            parameters.add(
                new ProcedureParameter(parameterName, descriptor)
            );
        }

        consume(
            TokenType.END_PI,
            "Expected END-PI to close parameter interface."
        );

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after END-PI."
        );

        return new ProcedureInterface(parameters, returnType);
    }
    private List<Statement> parseStatementsUntil(
            TokenType... terminators) {

        List<Statement> statements = new ArrayList<>();

        while (!isAtEnd() && !checkAny(terminators)) {
            if (check(TokenType.DCL_PROC)) {
                throw error(
                    peek(),
                    "Nested procedure declarations are not supported."
                );
            }

            statements.add(declarationOrStatement());
        }

        return statements;
    }

   private Statement declarationOrStatement() {

    if (match(TokenType.DCL_S)) {
        return variableDeclaration();
    }

    if (match(TokenType.DSPLY)) {
        return displayStatement();
    }

    if (match(TokenType.IF)) {
        return ifStatement();
    }

    if (match(TokenType.DOW)) {
        return doWhileStatement();
    }

    if (match(TokenType.INLR)) {
        return programEndStatement();
    }

    if (match(TokenType.RETURN)) {
        return returnStatement();
    }

    // Recognize procedure calls and variable assignments.
    if (check(TokenType.IDENTIFIER)) {
        if (current + 1 < tokens.size()
                && tokens.get(current + 1).getType()
                    == TokenType.LEFT_PAREN) {
            return procedureCallStatement();
        }

        return assignmentStatement();
    }

    throw error(
        peek(),
        "Expected a declaration, assignment, DSPLY, IF or DOW statement."
    );
}

    private Statement variableDeclaration() {

        Token name = consume(
            TokenType.IDENTIFIER,
            "Expected variable name after DCL-S."
        );

        Token dataType = consumeDataType();
        DataTypeDescriptor descriptor =
            parseDataTypeDescriptor(dataType);

        Optional<Expression> initializer = Optional.empty();

        if (match(TokenType.INZ)) {
            consume(
                TokenType.LEFT_PAREN,
                "Expected '(' after INZ."
            );

            initializer = Optional.of(expression());

            consume(
                TokenType.RIGHT_PAREN,
                "Expected ')' after INZ value."
            );
        }

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after variable declaration."
        );

        return new VariableDeclarationStatement(
            name,
            dataType,
            descriptor,
            initializer
        );
    }

    private DataTypeDescriptor parseDataTypeDescriptor(
            Token dataType) {

        Integer length = null;
        Integer precision = null;
        Integer scale = null;

        if (match(TokenType.LEFT_PAREN)) {

            Token firstNumber = consume(
                TokenType.INTEGER,
                "Expected numeric length or precision."
            );

            int firstValue = parsePositiveNumber(firstNumber);

            if (dataType.getType() == TokenType.PACKED
                    || dataType.getType() == TokenType.ZONED) {

                precision = firstValue;

                if (precision > 63) {
                    throw error(firstNumber,
                        "Precision cannot exceed 63.");
                }

                if (match(TokenType.COLON)) {
                    Token scaleToken = consume(
                        TokenType.INTEGER,
                        "Expected scale after ':'."
                    );
                    scale = parseNonNegativeNumber(scaleToken);
                } else {
                    scale = 0;
                }

                if (scale > precision) {
                    throw error(firstNumber,
                        "Scale cannot exceed precision.");
                }

            } else {
                length = firstValue;
            }

            consume(
                TokenType.RIGHT_PAREN,
                "Expected ')' after data type parameters."
            );
        }

        if ((dataType.getType() == TokenType.CHAR
                || dataType.getType() == TokenType.VARCHAR)
                && length == null) {
            throw error(dataType,
                "CHAR and VARCHAR declarations require a length.");
        }

        if ((dataType.getType() == TokenType.PACKED
                || dataType.getType() == TokenType.ZONED)
                && precision == null) {
            throw error(dataType,
                "PACKED and ZONED declarations require precision.");
        }

        return new DataTypeDescriptor(
            dataType.getType(),
            length,
            precision,
            scale
        );
    }
    private Token consumeDataType() {

        if (match(
                TokenType.INT,
                TokenType.CHAR,
                TokenType.VARCHAR,
                TokenType.PACKED,
                TokenType.ZONED
        )) {
            return previous();
        }

        throw error(
            peek(),
            "Expected a supported data type."
        );
    }

    private int parsePositiveNumber(Token token) {
        try {
            int value = Integer.parseInt(token.getLexeme());

            if (value <= 0) {
                throw error(token, "Value must be greater than zero.");
            }

            return value;
        } catch (NumberFormatException exception) {
            throw error(token, "Numeric parameter is out of range.");
        }
    }

    private int parseNonNegativeNumber(Token token) {
        try {
            int value = Integer.parseInt(token.getLexeme());

            if (value < 0) {
                throw error(token, "Scale cannot be negative.");
            }

            return value;
        } catch (NumberFormatException exception) {
            throw error(token, "Scale is out of range.");
        }
    }
    private Statement procedureCallStatement() {
        Token name = consume(
            TokenType.IDENTIFIER,
            "Expected procedure name."
        );

        ProcedureCallExpression call = procedureCallExpression(name);

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after procedure call."
        );

        return new ProcedureCallStatement(
            call.getProcedureName(),
            call.getArguments(),
            name
        );
    }

    private BuiltInFunctionExpression builtInFunctionExpression(Token name) {

        consume(
            TokenType.LEFT_PAREN,
            "Expected '(' after built-in function name."
        );

        List<Expression> arguments = new ArrayList<>();

        if (!check(TokenType.RIGHT_PAREN)) {
            do {
                arguments.add(expression());
            } while (match(TokenType.COLON));
        }

        consume(
            TokenType.RIGHT_PAREN,
            "Expected ')' after built-in function arguments."
        );

        return new BuiltInFunctionExpression(
            name.getLexeme(),
            arguments
        );
    }
    private ProcedureCallExpression procedureCallExpression(Token name) {
        consume(
            TokenType.LEFT_PAREN,
            "Expected '(' after procedure name."
        );

        List<Expression> arguments = new ArrayList<>();

        if (!check(TokenType.RIGHT_PAREN)) {
            do {
                arguments.add(expression());
            } while (match(TokenType.COMMA));
        }

        consume(
            TokenType.RIGHT_PAREN,
            "Expected ')' after procedure arguments."
        );

        return new ProcedureCallExpression(
            name.getLexeme(),
            arguments
        );
    }
    private Statement assignmentStatement() {

        Token name = consume(
            TokenType.IDENTIFIER,
            "Expected variable name."
        );

        consume(
            TokenType.ASSIGN,
            "Expected '=' after variable name."
        );

        Expression value = expression();

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after assignment."
        );

        return new AssignmentStatement(
            new VariableExpression(name.getLexeme()),
            value,
            name
        );
    }

    private Statement programEndStatement() {
        Token sourceToken = previous();

        consume(
            TokenType.ASSIGN,
            "Expected '=' after *INLR."
        );

        boolean enabled;

        if (match(TokenType.ON)) {
            enabled = true;
        } else if (match(TokenType.OFF)) {
            enabled = false;
        } else {
            throw error(
                peek(),
                "Expected *ON or *OFF after *INLR =."
            );
        }

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after *INLR assignment."
        );

        return new ProgramEndStatement(enabled, sourceToken);
    }
    private Statement returnStatement() {
        Token sourceToken = previous();
        if (!insideProcedure) {
            throw error(
                sourceToken,
                "RETURN is only valid inside a procedure."
            );
        }

        Expression returnExpression = null;

        if (!check(TokenType.SEMICOLON)) {
            returnExpression = expression();
        }

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after RETURN statement."
        );

        return new ReturnStatement(returnExpression, sourceToken);
    }
    private Statement displayStatement() {
        Token sourceToken = previous();

        Expression value = expression();

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after DSPLY statement."
        );

        return new DisplayStatement(value, sourceToken);
    }

    private Statement ifStatement() {
        Token sourceToken = previous();

        Expression condition = expression();

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after IF condition."
        );

        List<Statement> thenBranch = parseStatementsUntil(
            TokenType.ELSE,
            TokenType.ENDIF
        );

        List<Statement> elseBranch = new ArrayList<>();

        if (match(TokenType.ELSE)) {

            consume(
                TokenType.SEMICOLON,
                "Expected ';' after ELSE."
            );

            elseBranch = parseStatementsUntil(
                TokenType.ENDIF
            );
        }

        consume(
            TokenType.ENDIF,
            "Expected ENDIF to close IF statement."
        );

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after ENDIF."
        );

        return new IfStatement(
            condition,
            thenBranch,
            elseBranch,
            sourceToken
        );
    }

    private Statement doWhileStatement() {
        Token sourceToken = previous();

        Expression condition = expression();

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after DOW condition."
        );

        List<Statement> body = parseStatementsUntil(
            TokenType.ENDDO
        );

        consume(
            TokenType.ENDDO,
            "Expected ENDDO to close DOW loop."
        );

        consume(
            TokenType.SEMICOLON,
            "Expected ';' after ENDDO."
        );

        return new DoWhileStatement(
            condition,
            body,
            sourceToken
        );
    }

    private Expression expression() {
        return logicalOr();
    }

    private Expression logicalOr() {

        Expression expression = logicalAnd();

        while (match(TokenType.OR)) {
            Token operator = previous();
            Expression right = logicalAnd();

            expression = new BinaryExpression(
                expression,
                operator,
                right
            );
        }

        return expression;
    }

    private Expression logicalAnd() {

        Expression expression = logicalNot();

        while (match(TokenType.AND)) {
            Token operator = previous();
            Expression right = logicalNot();

            expression = new BinaryExpression(
                expression,
                operator,
                right
            );
        }

        return expression;
    }

    private Expression logicalNot() {

        if (match(TokenType.NOT)) {
            Token operator = previous();

            return new UnaryExpression(
                operator,
                logicalNot()
            );
        }

        return comparison();
    }

    private Expression comparison() {

        Expression expression = term();

        while (match(
                TokenType.GREATER_THAN,
                TokenType.LESS_THAN,
                TokenType.GREATER_THAN_OR_EQUAL,
                TokenType.LESS_THAN_OR_EQUAL,
                TokenType.NOT_EQUAL,
                TokenType.ASSIGN
        )) {

            Token operator = previous();
            Expression right = term();

            expression = new BinaryExpression(
                expression,
                operator,
                right
            );
        }

        return expression;
    }

    private Expression term() {

        Expression expression = factor();

        while (match(
                TokenType.PLUS,
                TokenType.MINUS
        )) {

            Token operator = previous();
            Expression right = factor();

            expression = new BinaryExpression(
                expression,
                operator,
                right
            );
        }

        return expression;
    }

    private Expression factor() {

        Expression expression = unary();

        while (match(
                TokenType.MULTIPLY,
                TokenType.DIVIDE
        )) {

            Token operator = previous();
            Expression right = unary();

            expression = new BinaryExpression(
                expression,
                operator,
                right
            );
        }

        return expression;
    }

    private Expression unary() {

        if (match(
                TokenType.MINUS,
                TokenType.PLUS
        )) {

            Token operator = previous();
            Expression right = unary();

            return new UnaryExpression(
                operator,
                right
            );
        }

        return primary();
    }

    private Expression primary() {

        if (match(TokenType.INTEGER)) {
            try {
                return new LiteralExpression(
                    Integer.parseInt(previous().getLexeme())
                );
            } catch (NumberFormatException exception) {
                throw error(
                    previous(),
                    "Integer literal is outside the supported range."
                );
            }
        }

        if (match(TokenType.DECIMAL)) {
            try {
                return new LiteralExpression(
                    new BigDecimal(previous().getLexeme())
                );
            } catch (NumberFormatException exception) {
                throw error(
                    previous(),
                    "Invalid decimal literal."
                );
            }
        }

        if (match(TokenType.STRING)) {
            return new LiteralExpression(
                previous().getLexeme()
            );
        }

        if (match(TokenType.BUILT_IN_FUNCTION)) {
            return builtInFunctionExpression(previous());
        }
        if (match(TokenType.IDENTIFIER)) {
            Token name = previous();

            if (check(TokenType.LEFT_PAREN)) {
                String functionName = name.getLexeme();

                if (functionName.equalsIgnoreCase("CAT")
                        || functionName.equalsIgnoreCase("CHECK")
                        || functionName.equalsIgnoreCase("CHECKR")
                        || functionName.equalsIgnoreCase("SCAN")) {
                    return builtInFunctionExpression(name);
                }

                return procedureCallExpression(name);
            }

            return new VariableExpression(name.getLexeme());
        }

        if (match(TokenType.LEFT_PAREN)) {

            Expression expression = expression();

            consume(
                TokenType.RIGHT_PAREN,
                "Expected ')' after expression."
            );

            return expression;
        }

        throw error(
            peek(),
            "Expected an expression."
        );
    }

    private boolean checkAny(TokenType... types) {

        for (TokenType type : types) {
            if (check(type)) {
                return true;
            }
        }

        return false;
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
        return peek().getType() == type;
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

    private Token consume(
            TokenType type,
            String message) {

        if (check(type)) {
            return advance();
        }

        throw error(peek(), message);
    }

    private ParseException error(
            Token token,
            String message) {

        return new ParseException(
            message,
            token.getLine(),
            token.getColumn()
        );
    }
}
