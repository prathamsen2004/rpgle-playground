
package com.rpgle.ast.expression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LiteralExpressionTest {

    @Test
    void shouldStoreIntegerValue() {
        LiteralExpression expression =
                new LiteralExpression(100);

        assertEquals(100, expression.getValue());
    }

    @Test
    void shouldStoreDecimalValue() {
        LiteralExpression expression =
                new LiteralExpression(25.50);

        assertEquals(25.50, expression.getValue());
    }

    @Test
    void shouldStoreStringValue() {
        LiteralExpression expression =
                new LiteralExpression("Hello RPGLE");

        assertEquals("Hello RPGLE", expression.getValue());
    }

    @Test
    void shouldAllowNullValue() {
        LiteralExpression expression =
                new LiteralExpression(null);

        assertNull(expression.getValue());
    }
}
