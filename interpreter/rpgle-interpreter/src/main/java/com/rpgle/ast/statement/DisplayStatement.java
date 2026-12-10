
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;

import java.util.Objects;

/**
 * Represents a DSPLY statement in an RPGLE program.
 *
 * Example: DSPLY 'Hello World';
 */
public class DisplayStatement implements Statement {

    private final Expression expression;

    public DisplayStatement(Expression expression) {
        this.expression = Objects.requireNonNull(
            expression,
            "Display expression cannot be null."
        );
    }

    public Expression getExpression() {
        return expression;
    }
}
