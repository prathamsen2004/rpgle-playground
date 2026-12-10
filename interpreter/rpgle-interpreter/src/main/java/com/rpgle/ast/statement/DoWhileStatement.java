
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;

import java.util.List;
import java.util.Objects;

/**
 * Represents a DOW (Do While) loop in an RPGLE program.
 *
 * Example:
 * DOW COUNT < 5;
 *     COUNT = COUNT + 1;
 * ENDDO;
 */
public class DoWhileStatement implements Statement {

    private final Expression condition;
    private final List<Statement> body;

    public DoWhileStatement(
            Expression condition,
            List<Statement> body) {

        this.condition = Objects.requireNonNull(
            condition, "DOW condition cannot be null."
        );

        this.body = List.copyOf(
            Objects.requireNonNull(
                body, "DOW body cannot be null."
            )
        );
    }

    public Expression getCondition() {
        return condition;
    }

    public List<Statement> getBody() {
        return body;
    }
}
