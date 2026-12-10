
package com.rpgle.ast.expression;

import com.rpgle.token.Token;

/**
 * Represents a unary operation on a single expression.
 *
 * Examples: -A, +10
 */
public class UnaryExpression implements Expression {

    private final Token operator;
    private final Expression right;

    public UnaryExpression(Token operator, Expression right) {

        if (operator == null || right == null) {
            throw new IllegalArgumentException(
                "Unary expression components cannot be null."
            );
        }

        this.operator = operator;
        this.right = right;
    }

    public Token getOperator() {
        return operator;
    }

    public Expression getRight() {
        return right;
    }
}
