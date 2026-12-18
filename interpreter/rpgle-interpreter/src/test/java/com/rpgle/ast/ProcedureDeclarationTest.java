package com.rpgle.ast;

import com.rpgle.token.TokenType;

import com.rpgle.token.Token;

import com.rpgle.ast.statement.DataTypeDescriptor;

import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.ast.statement.DisplayStatement;
import com.rpgle.ast.statement.Statement;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProcedureDeclarationTest {

    @Test
    void shouldStoreProcedureNameAndBody() {
        DisplayStatement display =
            new DisplayStatement(new LiteralExpression("Hello"));

        ProcedureDeclaration procedure =
            new ProcedureDeclaration("CalculateTotal", List.of(display));

        assertEquals("CalculateTotal", procedure.getName());
        assertEquals(1, procedure.getBody().size());
        assertSame(display, procedure.getBody().get(0));
    }

    @Test
    void shouldAllowEmptyProcedureBody() {
        ProcedureDeclaration procedure =
            new ProcedureDeclaration("EmptyProcedure", List.of());

        assertTrue(procedure.getBody().isEmpty());
    }

    @Test
    void shouldMakeProcedureBodyImmutable() {
        DisplayStatement display =
            new DisplayStatement(new LiteralExpression("Hello"));

        List<Statement> body = new ArrayList<>(List.of(display));

        ProcedureDeclaration procedure =
            new ProcedureDeclaration("TestProcedure", body);

        body.clear();

        assertEquals(1, procedure.getBody().size());

        assertThrows(
            UnsupportedOperationException.class,
            () -> procedure.getBody().add(display)
        );
    }

    @Test
    void shouldRejectNullProcedureName() {
        assertThrows(
            NullPointerException.class,
            () -> new ProcedureDeclaration(null, List.of())
        );
    }

    @Test
    void shouldRejectBlankProcedureName() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProcedureDeclaration(" ", List.of())
        );
    }

    @Test
    void shouldRejectNullProcedureBody() {
        assertThrows(
            NullPointerException.class,
            () -> new ProcedureDeclaration("TestProcedure", null)
        );
    }

    @Test
    void shouldStoreProcedureParameters() {
        Token name = new Token(TokenType.IDENTIFIER, "NAME", 2, 5);
        DataTypeDescriptor type =
            new DataTypeDescriptor(TokenType.CHAR, 20, null, null);
        ProcedureParameter parameter = new ProcedureParameter(name, type);

        ProcedureDeclaration procedure =
            new ProcedureDeclaration("GREET", List.of(parameter), List.of());

        assertEquals(1, procedure.getParameters().size());
        assertSame(parameter, procedure.getParameters().get(0));
    }

    @Test
    void shouldDefaultToEmptyParametersForOldConstructor() {
        ProcedureDeclaration procedure =
            new ProcedureDeclaration("GREET", List.of());

        assertTrue(procedure.getParameters().isEmpty());
    }

    @Test
    void shouldMakeProcedureParametersImmutable() {
        Token name = new Token(TokenType.IDENTIFIER, "NAME", 2, 5);
        DataTypeDescriptor type =
            new DataTypeDescriptor(TokenType.CHAR, 20, null, null);
        ProcedureParameter parameter = new ProcedureParameter(name, type);

        List<ProcedureParameter> parameters =
            new ArrayList<>(List.of(parameter));

        ProcedureDeclaration procedure =
            new ProcedureDeclaration("GREET", parameters, List.of());

        parameters.clear();

        assertEquals(1, procedure.getParameters().size());
        assertThrows(
            UnsupportedOperationException.class,
            () -> procedure.getParameters().add(parameter)
        );
    }

    @Test
    void shouldRejectNullProcedureParameters() {
        assertThrows(
            NullPointerException.class,
            () -> new ProcedureDeclaration("GREET", null, List.of())
        );
    }
}