
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class VariableDeclarationStatementTest {

    @Test
    void shouldStoreDeclarationDetails() {
        Token name = new Token(
                TokenType.IDENTIFIER, "TOTAL", 1, 1
        );

        Token dataType = new Token(
                TokenType.INT, "INT", 1, 7
        );

        LiteralExpression initializer =
                new LiteralExpression(100);

        VariableDeclarationStatement statement =
                new VariableDeclarationStatement(
                        name, dataType, Optional.of(initializer)
                );

        assertSame(name, statement.getName());
        assertSame(dataType, statement.getDataType());
        assertEquals(
                Optional.of(initializer),
                statement.getInitializer()
        );
    }

    @Test
    void shouldSupportDeclarationWithoutInitializer() {
        Token name = new Token(
                TokenType.IDENTIFIER, "TOTAL", 1, 1
        );

        Token dataType = new Token(
                TokenType.INT, "INT", 1, 7
        );

        VariableDeclarationStatement statement =
                new VariableDeclarationStatement(
                        name, dataType, Optional.empty()
                );

        assertTrue(statement.getInitializer().isEmpty());
    }

    @Test
    void shouldRejectNullDeclarationFields() {
        Token name = new Token(
                TokenType.IDENTIFIER, "TOTAL", 1, 1
        );

        Token dataType = new Token(
                TokenType.INT, "INT", 1, 7
        );

        assertThrows(
            NullPointerException.class,
            () -> new VariableDeclarationStatement(
                null, dataType, Optional.empty()
            )
        );

        assertThrows(
            NullPointerException.class,
            () -> new VariableDeclarationStatement(
                name, null, Optional.empty()
            )
        );

        assertThrows(
            NullPointerException.class,
            () -> new VariableDeclarationStatement(
                name, dataType, null
            )
        );
    }
}
