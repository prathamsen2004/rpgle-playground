
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.ast.expression.VariableExpression;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentStatementTest {

    @Test
    void shouldStoreTargetAndValue() {
        VariableExpression target =
                new VariableExpression("TOTAL");

        LiteralExpression value =
                new LiteralExpression(100);

        AssignmentStatement statement =
                new AssignmentStatement(target, value);

        assertSame(target, statement.getTarget());
        assertSame(value, statement.getValue());
    }

    @Test
    void shouldRejectNullTarget() {
        assertThrows(
            NullPointerException.class,
            () -> new AssignmentStatement(
                null, new LiteralExpression(100)
            )
        );
    }

    @Test
    void shouldRejectNullValue() {
        assertThrows(
            NullPointerException.class,
            () -> new AssignmentStatement(
                new VariableExpression("TOTAL"), null
            )
        );
    }
}
