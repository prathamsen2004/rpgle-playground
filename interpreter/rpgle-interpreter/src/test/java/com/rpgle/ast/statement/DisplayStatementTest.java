
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.LiteralExpression;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DisplayStatementTest {

    @Test
    void shouldStoreExpression() {
        LiteralExpression expression =
                new LiteralExpression("Hello RPGLE");

        DisplayStatement statement =
                new DisplayStatement(expression);

        assertSame(expression, statement.getExpression());
    }

    @Test
    void shouldRejectNullExpression() {
        assertThrows(
            NullPointerException.class,
            () -> new DisplayStatement(null)
        );
    }
}
