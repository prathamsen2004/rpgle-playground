
package com.rpgle.ast.expression;

/**
 * Represents a literal value in an RPGLE expression.
 */
public class LiteralExpression implements Expression {

    private final Object value;

    public LiteralExpression(Object value) {
        this.value = value;
    }

    public Object getValue() {
        return value;
    }
}
