package com.rpgle.ast.statement;

import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class VariableDeclarationStatementTest {

    @Test
    void shouldCreateIntegerDataTypeDescriptor() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.INT, 10, null, null);

        assertEquals(TokenType.INT, descriptor.getType());
        assertEquals(10, descriptor.getLength());
    }

    @Test
    void shouldCreateCharacterDataTypeDescriptor() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.CHAR, 30, null, null);

        assertEquals(TokenType.CHAR, descriptor.getType());
        assertEquals(30, descriptor.getLength());
    }

    @Test
    void shouldCreatePackedDataTypeDescriptor() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 9, 2);

        assertEquals(TokenType.PACKED, descriptor.getType());
        assertEquals(9, descriptor.getPrecision());
        assertEquals(2, descriptor.getScale());
    }

    @Test
    void shouldCreateZonedDataTypeDescriptor() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.ZONED, null, 7, 2);

        assertEquals(TokenType.ZONED, descriptor.getType());
        assertEquals(7, descriptor.getPrecision());
        assertEquals(2, descriptor.getScale());
    }

    @Test
    void shouldRejectInvalidLength() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new DataTypeDescriptor(
                TokenType.CHAR, 0, null, null
            )
        );
    }

    @Test
    void shouldRejectInvalidPrecision() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new DataTypeDescriptor(
                TokenType.PACKED, null, 0, 0
            )
        );
    }

    @Test
    void shouldRejectScaleGreaterThanPrecision() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new DataTypeDescriptor(
                TokenType.PACKED, null, 5, 6
            )
        );
    }

    @Test
    void shouldCreateDeclarationWithDescriptor() {
        Token name = new Token(
            TokenType.IDENTIFIER, "AGE", 1, 1, 1, 4
        );

        Token dataType = new Token(
            TokenType.INT, "INT", 1, 5, 1, 8
        );

        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.INT, 10, null, null);

        VariableDeclarationStatement statement =
            new VariableDeclarationStatement(
                name,
                dataType,
                descriptor,
                Optional.of(new LiteralExpression(25))
            );

        assertEquals("AGE", statement.getName().getLexeme());
        assertEquals(TokenType.INT,
            statement.getDataTypeDescriptor().getType());
        assertEquals(10,
            statement.getDataTypeDescriptor().getLength());
        assertTrue(statement.getInitializer().isPresent());
    }

    @Test
    void shouldPreserveBackwardCompatibleConstructor() {
        Token name = new Token(
            TokenType.IDENTIFIER, "COUNT", 1, 1, 1, 6
        );

        Token dataType = new Token(
            TokenType.INT, "INT", 1, 7, 1, 10
        );

        VariableDeclarationStatement statement =
            new VariableDeclarationStatement(
                name,
                dataType,
                Optional.empty()
            );

        assertEquals(TokenType.INT,
            statement.getDataTypeDescriptor().getType());
        assertTrue(statement.getInitializer().isEmpty());
    }

    @Test
    void shouldRejectPrecisionForIntegerType() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new DataTypeDescriptor(
                TokenType.INT, null, 5, 2
            )
        );
    }

    @Test
    void shouldRejectPrecisionForCharType() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new DataTypeDescriptor(
                TokenType.CHAR, 10, 5, 2
            )
        );
    }

    @Test
    void shouldRejectLengthForPackedType() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new DataTypeDescriptor(
                TokenType.PACKED, 10, 5, 2
            )
        );
    }

    @Test
    void shouldRejectPackedWithoutScale() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new DataTypeDescriptor(
                TokenType.PACKED, null, 5, null
            )
        );
    }
}
