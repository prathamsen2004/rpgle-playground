package com.rpgle.ast;

import com.rpgle.ast.statement.DataTypeDescriptor;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProcedureParameterTest {

    @Test
    void shouldStoreParameterNameAndDataType() {
        Token name = new Token(TokenType.IDENTIFIER, "NAME", 2, 5);

        DataTypeDescriptor dataType =
            new DataTypeDescriptor(TokenType.CHAR, 20, null, null);

        ProcedureParameter parameter =
            new ProcedureParameter(name, dataType);

        assertEquals("NAME", parameter.getName().getLexeme());
        assertEquals(TokenType.CHAR, parameter.getDataType().getType());
        assertEquals(20, parameter.getDataType().getLength());
    }

    @Test
    void shouldRejectNullName() {
        DataTypeDescriptor dataType =
            new DataTypeDescriptor(TokenType.INT, null, null, null);

        assertThrows(
            NullPointerException.class,
            () -> new ProcedureParameter(null, dataType)
        );
    }

    @Test
    void shouldRejectNullDataType() {
        Token name = new Token(TokenType.IDENTIFIER, "NAME", 2, 5);

        assertThrows(
            NullPointerException.class,
            () -> new ProcedureParameter(name, null)
        );
    }
}