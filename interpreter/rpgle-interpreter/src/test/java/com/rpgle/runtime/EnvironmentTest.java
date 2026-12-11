
package com.rpgle.runtime;

import com.rpgle.token.TokenType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnvironmentTest {

    private Environment environment;

    @BeforeEach
    void setUp() {
        environment = new Environment();
    }

    @Test
    void shouldDeclareIntegerWithDefaultValue() {
        environment.declare("COUNT", TokenType.INT, null);

        assertEquals(0, environment.get("COUNT"));
    }

    @Test
    void shouldDeclareStringWithDefaultValue() {
        environment.declare("NAME", TokenType.CHAR, null);

        assertEquals("", environment.get("NAME"));
    }

    @Test
    void shouldStoreAndRetrieveVariableValue() {
        environment.declare("COUNT", TokenType.INT, 10);

        assertEquals(10, environment.get("COUNT"));
    }

    @Test
    void shouldUpdateVariableValue() {
        environment.declare("COUNT", TokenType.INT, 10);

        environment.assign("COUNT", 20);

        assertEquals(20, environment.get("COUNT"));
    }

    @Test
    void shouldRejectDuplicateDeclaration() {
        environment.declare("COUNT", TokenType.INT, null);

        assertThrows(
            IllegalStateException.class,
            () -> environment.declare("COUNT", TokenType.INT, null)
        );
    }

    @Test
    void shouldRejectUndeclaredVariableAccess() {
        assertThrows(
            IllegalStateException.class,
            () -> environment.get("UNKNOWN")
        );
    }

    @Test
    void shouldRejectAssignmentToUndeclaredVariable() {
        assertThrows(
            IllegalStateException.class,
            () -> environment.assign("UNKNOWN", 10)
        );
    }

    @Test
    void shouldRejectIncompatibleIntegerValue() {
        environment.declare("COUNT", TokenType.INT, null);

        assertThrows(
            IllegalArgumentException.class,
            () -> environment.assign("COUNT", "HELLO")
        );
    }

    @Test
    void shouldRejectIncompatibleStringValue() {
        environment.declare("NAME", TokenType.VARCHAR, null);

        assertThrows(
            IllegalArgumentException.class,
            () -> environment.assign("NAME", 100)
        );
    }

    @Test
    void shouldTreatVariableNamesCaseInsensitively() {
        environment.declare("COUNT", TokenType.INT, 10);

        assertEquals(10, environment.get("count"));

        environment.assign("Count", 25);

        assertEquals(25, environment.get("COUNT"));
    }
}
