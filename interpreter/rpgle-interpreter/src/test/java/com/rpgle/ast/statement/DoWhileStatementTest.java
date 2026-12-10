
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.ast.expression.VariableExpression;
import com.rpgle.ast.expression.BinaryExpression;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DoWhileStatementTest {

    @Test
    void shouldStoreConditionAndBody() {
        BinaryExpression condition = new BinaryExpression(
                new VariableExpression("COUNT"),
                new Token(TokenType.LESS_THAN, "<", 1, 6),
                new LiteralExpression(10)
        );

        DisplayStatement display =
                new DisplayStatement(new VariableExpression("COUNT"));

        DoWhileStatement statement = new DoWhileStatement(
                condition,
                List.of(display)
        );

        assertSame(condition, statement.getCondition());
        assertEquals(List.of(display), statement.getBody());
    }

    @Test
    void shouldAllowEmptyBody() {
        DoWhileStatement statement = new DoWhileStatement(
                new LiteralExpression(false),
                List.of()
        );

        assertTrue(statement.getBody().isEmpty());
    }

    @Test
    void shouldMakeBodyImmutable() {
        DisplayStatement display =
                new DisplayStatement(new LiteralExpression("Hello"));

        List<Statement> body =
                new java.util.ArrayList<>(List.of(display));

        DoWhileStatement statement = new DoWhileStatement(
                new LiteralExpression(true),
                body
        );

        body.clear();

        assertEquals(1, statement.getBody().size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> statement.getBody().add(display)
        );
    }
}
