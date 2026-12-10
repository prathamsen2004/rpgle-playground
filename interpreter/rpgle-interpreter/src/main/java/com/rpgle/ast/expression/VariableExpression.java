
package com.rpgle.ast.expression;

/**
 * Represents a reference to a declared variable.
 */
public class VariableExpression implements Expression {

    private final String name;

    public VariableExpression(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Variable name cannot be null or blank."
            );
        }

        this.name = name;
    }

    public String getName() {
        return name;
    }
}
