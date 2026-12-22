package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;
import com.rpgle.token.Token;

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
    private final Token sourceToken;

    public DoWhileStatement(
            Expression condition,
            List<Statement> body) {
        this(condition, body, null);
    }

    public DoWhileStatement(
            Expression condition,
            List<Statement> body,
            Token sourceToken) {

        this.condition = Objects.requireNonNull(
            condition, "DOW condition cannot be null."
        );

        this.body = List.copyOf(
            Objects.requireNonNull(
                body, "DOW body cannot be null."
            )
        );

        this.sourceToken = sourceToken;
    }

    public Expression getCondition() {
        return condition;
    }

    public List<Statement> getBody() {
        return body;
    }

    @Override
    public Token getSourceToken() {
        return sourceToken;
    }
}