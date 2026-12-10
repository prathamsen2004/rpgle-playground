
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;

import java.util.List;
import java.util.Objects;

/**
 * Represents an IF-ELSE statement in an RPGLE program.
 */
public class IfStatement implements Statement {

    private final Expression condition;
    private final List<Statement> thenBranch;
    private final List<Statement> elseBranch;

    public IfStatement(
            Expression condition,
            List<Statement> thenBranch,
            List<Statement> elseBranch) {

        this.condition = Objects.requireNonNull(
            condition, "IF condition cannot be null."
        );

        this.thenBranch = List.copyOf(
            Objects.requireNonNull(
                thenBranch, "THEN branch cannot be null."
            )
        );

        this.elseBranch = List.copyOf(
            Objects.requireNonNull(
                elseBranch, "ELSE branch cannot be null."
            )
        );
    }

    public Expression getCondition() {
        return condition;
    }

    public List<Statement> getThenBranch() {
        return thenBranch;
    }

    public List<Statement> getElseBranch() {
        return elseBranch;
    }
}
