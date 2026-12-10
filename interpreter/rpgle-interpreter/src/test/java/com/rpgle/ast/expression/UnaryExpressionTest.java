
package com.rpgle.ast.expression;

import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UnaryExpressionTest {

    @Test
    void shouldStoreOperatorAndOperand() {
        Token operator = new Token(
                TokenType.MINUS, "-", 1, 1
        );
        LiteralExpression operand =
                new LiteralExpression(10);

        UnaryExpression expression =
                new UnaryExpression(operator, operand);

        assertSame(operator, expression.getOperator());
        assertSame(operand, expression.getRight());
    }

    @Test
    void shouldRejectNullOperator() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new UnaryExpression(
                null, new LiteralExpression(10)
            )
        );
    }

    @Test
    void shouldRejectNullOperand() {
        Token operator = new Token(
                TokenType.MINUS, "-", 1, 1
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new UnaryExpression(operator, null)
        );
    }
}
