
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

    @Test
    void shouldStoreProcedureDeclarations() {
        ProcedureDeclaration procedure =
            new ProcedureDeclaration("CalculateTotal", List.of());

        Program program =
            new Program(List.of(), List.of(procedure));

        assertEquals(1, program.getProcedures().size());
        assertSame(procedure, program.getProcedures().get(0));
    }

    @Test
    void shouldInitializeEmptyProceduresWithExistingConstructor() {
        Program program = new Program(List.of());

        assertTrue(program.getProcedures().isEmpty());
    }

    @Test
    void shouldMakeProcedureListImmutable() {
        ProcedureDeclaration procedure =
            new ProcedureDeclaration("TestProcedure", List.of());

        List<ProcedureDeclaration> procedures =
            new java.util.ArrayList<>(List.of(procedure));

        Program program = new Program(List.of(), procedures);

        procedures.clear();

        assertEquals(1, program.getProcedures().size());

        assertThrows(
            UnsupportedOperationException.class,
            () -> program.getProcedures().add(procedure)
        );
    }

    @Test
    void shouldRejectNullProcedureList() {
        assertThrows(
            NullPointerException.class,
            () -> new Program(List.of(), null)
        );
    }}
