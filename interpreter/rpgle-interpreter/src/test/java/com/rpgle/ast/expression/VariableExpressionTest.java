
package com.rpgle.ast.expression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VariableExpressionTest {

    @Test
    void shouldStoreVariableName() {
        VariableExpression expression =
                new VariableExpression("CUSTOMER");

        assertEquals("CUSTOMER", expression.getName());
    }

    @Test
    void shouldAcceptVariableNameWithUnderscore() {
        VariableExpression expression =
                new VariableExpression("CUSTOMER_NAME");

        assertEquals("CUSTOMER_NAME", expression.getName());
    }

    @Test
    void shouldRejectNullVariableName() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new VariableExpression(null)
        );
    }

    @Test
    void shouldRejectBlankVariableName() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new VariableExpression("   ")
        );
    }
}
