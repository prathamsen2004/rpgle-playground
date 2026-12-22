package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;
import com.rpgle.token.Token;

import java.util.Objects;

/**
 * Represents a DSPLY statement in an RPGLE program.
 *
 * Example: DSPLY 'Hello World';
 */
public class DisplayStatement implements Statement {

    private final Expression expression;
    private final Token sourceToken;

    public DisplayStatement(Expression expression) {
        this(expression, null);
    }

    public DisplayStatement(
            Expression expression,
            Token sourceToken) {
        this.expression = Objects.requireNonNull(
            expression,
            "Display expression cannot be null."
        );
        this.sourceToken = sourceToken;
    }

    public Expression getExpression() {
        return expression;
    }

    @Override
    public Token getSourceToken() {
        return sourceToken;
    }
}