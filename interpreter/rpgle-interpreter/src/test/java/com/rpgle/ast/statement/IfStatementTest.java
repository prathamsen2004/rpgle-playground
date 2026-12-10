
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.ast.expression.VariableExpression;
import com.rpgle.ast.expression.BinaryExpression;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IfStatementTest {

    @Test
    void shouldStoreConditionAndBranches() {
        BinaryExpression condition = new BinaryExpression(
                new VariableExpression("TOTAL"),
                new Token(TokenType.GREATER_THAN, ">", 1, 7),
                new LiteralExpression(100)
        );

        DisplayStatement thenStatement =
                new DisplayStatement(new LiteralExpression("High"));

        DisplayStatement elseStatement =
                new DisplayStatement(new LiteralExpression("Low"));

        IfStatement statement = new IfStatement(
                condition,
                List.of(thenStatement),
                List.of(elseStatement)
        );

        assertSame(condition, statement.getCondition());
        assertEquals(List.of(thenStatement), statement.getThenBranch());
        assertEquals(List.of(elseStatement), statement.getElseBranch());
    }

    @Test
    void shouldAllowEmptyBranches() {
        IfStatement statement = new IfStatement(
                new LiteralExpression(true),
                List.of(),
                List.of()
        );

        assertTrue(statement.getThenBranch().isEmpty());
        assertTrue(statement.getElseBranch().isEmpty());
    }

    @Test
    void shouldMakeBranchesImmutable() {
        DisplayStatement display =
                new DisplayStatement(new LiteralExpression("Hello"));

        List<Statement> thenBranch =
                new java.util.ArrayList<>(List.of(display));

        IfStatement statement = new IfStatement(
                new LiteralExpression(true),
                thenBranch,
                List.of()
        );

        thenBranch.clear();

        assertEquals(1, statement.getThenBranch().size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> statement.getThenBranch().add(display)
        );
    }
}
