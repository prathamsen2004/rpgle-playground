
package com.rpgle.ast.expression;

import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BinaryExpressionTest {

    @Test
    void shouldStoreLeftOperandOperatorAndRightOperand() {

        LiteralExpression left =
                new LiteralExpression(10);

        Token operator = new Token(
                TokenType.PLUS, "+", 1, 4
        );

        LiteralExpression right =
                new LiteralExpression(20);

        BinaryExpression expression =
                new BinaryExpression(left, operator, right);

        assertSame(left, expression.getLeft());
        assertSame(operator, expression.getOperator());
        assertSame(right, expression.getRight());
    }

    @Test
    void shouldRejectNullLeftOperand() {
        Token operator = new Token(
                TokenType.PLUS, "+", 1, 1
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new BinaryExpression(
                null, operator, new LiteralExpression(10)
            )
        );
    }

    @Test
    void shouldRejectNullOperator() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new BinaryExpression(
                new LiteralExpression(10),
                null,
                new LiteralExpression(20)
            )
        );
    }

    @Test
    void shouldRejectNullRightOperand() {
        Token operator = new Token(
                TokenType.PLUS, "+", 1, 1
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new BinaryExpression(
                new LiteralExpression(10), operator, null
            )
        );
    }
}
