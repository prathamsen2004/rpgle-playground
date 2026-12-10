
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;
import com.rpgle.ast.expression.VariableExpression;

import java.util.Objects;

/**
 * Represents an assignment statement in an RPGLE program.
 *
 * Example: AGE = 25;
 */
public class AssignmentStatement implements Statement {

    private final VariableExpression target;
    private final Expression value;

    public AssignmentStatement(
            VariableExpression target,
            Expression value) {

        this.target = Objects.requireNonNull(
            target, "Assignment target cannot be null."
        );

        this.value = Objects.requireNonNull(
            value, "Assignment value cannot be null."
        );
    }

    public VariableExpression getTarget() {
        return target;
    }

    public Expression getValue() {
        return value;
    }
}
