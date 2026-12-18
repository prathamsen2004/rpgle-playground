
package com.rpgle.runtime;

import com.rpgle.ast.statement.DataTypeDescriptor;
import java.math.BigDecimal;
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

    @Test
    void shouldDeclarePackedWithScaledZeroDefault() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 7, 2);

        environment.declare("AMOUNT", descriptor, null);

        assertEquals(new BigDecimal("0.00"), environment.get("AMOUNT"));
    }

    @Test
    void shouldDeclareZonedWithScaledZeroDefault() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.ZONED, null, 5, 2);

        environment.declare("RATE", descriptor, null);

        assertEquals(new BigDecimal("0.00"), environment.get("RATE"));
    }

    @Test
    void shouldInitializePackedWithValidDecimal() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 7, 2);

        environment.declare(
            "AMOUNT", descriptor, new BigDecimal("12345.67")
        );

        assertEquals(new BigDecimal("12345.67"), environment.get("AMOUNT"));
    }

    @Test
    void shouldAssignValidZonedDecimal() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.ZONED, null, 7, 2);

        environment.declare("RATE", descriptor, null);
        environment.assign("RATE", new BigDecimal("123.45"));

        assertEquals(new BigDecimal("123.45"), environment.get("RATE"));
    }

    @Test
    void shouldRejectDecimalExceedingPrecision() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 5, 2);

        environment.declare("AMOUNT", descriptor, null);

        assertThrows(
            IllegalArgumentException.class,
            () -> environment.assign("AMOUNT", new BigDecimal("1234.56"))
        );
    }

    @Test
    void shouldRejectDecimalRequiringRounding() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 7, 2);

        environment.declare("AMOUNT", descriptor, null);

        assertThrows(
            IllegalArgumentException.class,
            () -> environment.assign("AMOUNT", new BigDecimal("12.345"))
        );
    }

    @Test
    void shouldAcceptSmallFractionAtMaximumScale() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 3, 3);

        environment.declare("AMOUNT", descriptor, new BigDecimal("0.001"));

        assertEquals(new BigDecimal("0.001"), environment.get("AMOUNT"));
    }

    @Test
    void shouldAcceptMaximumPositivePrecisionValue() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 5, 2);

        environment.declare("AMOUNT", descriptor, new BigDecimal("999.99"));

        assertEquals(new BigDecimal("999.99"), environment.get("AMOUNT"));
    }

    @Test
    void shouldAcceptMaximumNegativePrecisionValue() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 5, 2);

        environment.declare("AMOUNT", descriptor, new BigDecimal("-999.99"));

        assertEquals(new BigDecimal("-999.99"), environment.get("AMOUNT"));
    }

    @Test
    void shouldRejectValueExceedingIntegerPrecisionBoundary() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 5, 2);

        assertThrows(
            IllegalArgumentException.class,
            () -> environment.declare(
                "AMOUNT", descriptor, new BigDecimal("1000.00")
            )
        );
    }

    @Test
    void shouldAcceptExtraTrailingZerosWithoutRounding() {
        DataTypeDescriptor descriptor =
            new DataTypeDescriptor(TokenType.PACKED, null, 5, 2);

        environment.declare("AMOUNT", descriptor, new BigDecimal("1.2300"));

        assertEquals(new BigDecimal("1.23"), environment.get("AMOUNT"));
    }

    @Test
    void shouldReadVariableFromParentEnvironment() {
        environment.declare("COUNT", TokenType.INT, 10);

        Environment child = new Environment(environment);

        assertEquals(10, child.get("COUNT"));
    }

    @Test
    void shouldAllowChildVariableToShadowParentVariable() {
        environment.declare("COUNT", TokenType.INT, 10);

        Environment child = new Environment(environment);
        child.declare("COUNT", TokenType.INT, 20);

        assertEquals(20, child.get("COUNT"));
        assertEquals(10, environment.get("COUNT"));
    }

    @Test
    void shouldAssignShadowedVariableInChildEnvironment() {
        environment.declare("COUNT", TokenType.INT, 10);

        Environment child = new Environment(environment);
        child.declare("COUNT", TokenType.INT, 20);

        child.assign("COUNT", 30);

        assertEquals(30, child.get("COUNT"));
        assertEquals(10, environment.get("COUNT"));
    }

    @Test
    void shouldAssignParentVariableWhenNoLocalVariableExists() {
        environment.declare("COUNT", TokenType.INT, 10);

        Environment child = new Environment(environment);
        child.assign("COUNT", 40);

        assertEquals(40, environment.get("COUNT"));
        assertEquals(40, child.get("COUNT"));
    }

    @Test
    void shouldRejectDuplicateDeclarationInSameChildEnvironment() {
        Environment child = new Environment(environment);

        child.declare("COUNT", TokenType.INT, 10);

        assertThrows(
            IllegalStateException.class,
            () -> child.declare("COUNT", TokenType.INT, 20)
        );
    }

    @Test
    void shouldNotExposeChildVariableToParentEnvironment() {
        Environment child = new Environment(environment);
        child.declare("LOCAL_COUNT", TokenType.INT, 10);

        assertFalse(environment.isDeclared("LOCAL_COUNT"));

        assertThrows(
            IllegalStateException.class,
            () -> environment.get("LOCAL_COUNT")
        );
    }}