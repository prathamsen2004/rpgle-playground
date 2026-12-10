
package com.rpgle.ast.expression;

import com.rpgle.token.Token;

/**
 * Represents a binary operation between two expressions.
 *
 * Example: A + B
 */
public class BinaryExpression implements Expression {

    private final Expression left;
    private final Token operator;
    private final Expression right;

    public BinaryExpression(
            Expression left,
            Token operator,
            Expression right) {

        if (left == null || operator == null || right == null) {
            throw new IllegalArgumentException(
                "Binary expression components cannot be null."
            );
        }

        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    public Expression getLeft() {
        return left;
    }

    public Token getOperator() {
        return operator;
    }

    public Expression getRight() {
        return right;
    }
}
