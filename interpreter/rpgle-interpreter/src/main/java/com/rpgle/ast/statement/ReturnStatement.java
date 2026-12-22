package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;
import com.rpgle.token.Token;

public class ReturnStatement implements Statement {

    private final Expression expression;
    private final Token sourceToken;

    public ReturnStatement() {
        this(null, null);
    }

    public ReturnStatement(Expression expression) {
        this(expression, null);
    }

    public ReturnStatement(
            Expression expression,
            Token sourceToken) {
        this.expression = expression;
        this.sourceToken = sourceToken;
    }

    public Expression getExpression() {
        return expression;
    }

    public boolean hasValue() {
        return expression != null;
    }

    @Override
    public Token getSourceToken() {
        return sourceToken;
    }
}