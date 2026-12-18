package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;
import com.rpgle.ast.expression.LiteralExpression;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProcedureCallStatementTest {

    @Test
    void shouldStoreProcedureName() {
        ProcedureCallStatement statement =
            new ProcedureCallStatement("GREET");

        assertEquals("GREET", statement.getProcedureName());
    }

    @Test
    void shouldRejectNullProcedureName() {
        assertThrows(
            NullPointerException.class,
            () -> new ProcedureCallStatement(null)
        );
    }

    @Test
    void shouldRejectBlankProcedureName() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProcedureCallStatement("  ")
        );
    }

    @Test
    void shouldPreserveProcedureNameCase() {
        ProcedureCallStatement statement =
            new ProcedureCallStatement("Greet");

        assertEquals("Greet", statement.getProcedureName());
    }

    @Test
    void shouldStoreProcedureArguments() {
        List<Expression> arguments = List.of(
            new LiteralExpression("Pratham"),
            new LiteralExpression(25)
        );

        ProcedureCallStatement statement =
            new ProcedureCallStatement("GREET", arguments);

        assertEquals(2, statement.getArguments().size());
        assertEquals("Pratham",
            ((LiteralExpression) statement.getArguments().get(0)).getValue());
        assertEquals(25,
            ((LiteralExpression) statement.getArguments().get(1)).getValue());
    }

    @Test
    void shouldUseEmptyArgumentsWithLegacyConstructor() {
        ProcedureCallStatement statement =
            new ProcedureCallStatement("GREET");

        assertTrue(statement.getArguments().isEmpty());
    }

    @Test
    void shouldKeepArgumentsImmutable() {
        List<Expression> arguments = new ArrayList<>();
        arguments.add(new LiteralExpression("Pratham"));

        ProcedureCallStatement statement =
            new ProcedureCallStatement("GREET", arguments);

        arguments.add(new LiteralExpression("Another"));

        assertEquals(1, statement.getArguments().size());

        assertThrows(
            UnsupportedOperationException.class,
            () -> statement.getArguments().add(new LiteralExpression("Test"))
        );
    }

    @Test
    void shouldRejectNullArgumentList() {
        assertThrows(
            NullPointerException.class,
            () -> new ProcedureCallStatement("GREET", null)
        );
    }
}