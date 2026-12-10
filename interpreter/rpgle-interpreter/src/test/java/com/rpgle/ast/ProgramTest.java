
package com.rpgle.ast;

import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.ast.statement.DisplayStatement;
import com.rpgle.ast.statement.Statement;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProgramTest {

    @Test
    void shouldStoreProgramStatements() {
        DisplayStatement display =
                new DisplayStatement(
                        new LiteralExpression("Hello RPGLE")
                );

        Program program = new Program(List.of(display));

        assertEquals(1, program.getStatements().size());
        assertSame(display, program.getStatements().get(0));
    }

    @Test
    void shouldAllowEmptyProgram() {
        Program program = new Program(List.of());

        assertTrue(program.getStatements().isEmpty());
    }

    @Test
    void shouldMakeStatementsImmutable() {
        DisplayStatement display =
                new DisplayStatement(new LiteralExpression("Hello"));

        List<Statement> statements =
                new java.util.ArrayList<>(List.of(display));

        Program program = new Program(statements);

        statements.clear();

        assertEquals(1, program.getStatements().size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> program.getStatements().add(display)
        );
    }

    @Test
    void shouldRejectNullStatementsList() {
        assertThrows(
                NullPointerException.class,
                () -> new Program(null)
        );
    }
}
