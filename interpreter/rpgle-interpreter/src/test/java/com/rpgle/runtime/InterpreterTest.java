
package com.rpgle.runtime;

import com.rpgle.ast.Program;
import com.rpgle.lexer.Lexer;
import com.rpgle.parser.Parser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InterpreterTest {

    private List<String> execute(String source) {
        Program program = new Parser(
            new Lexer(source).tokenize()
        ).parseProgram();

        return new Interpreter().execute(program);
    }

    @Test
    void shouldExecuteDisplayStatement() {
        assertEquals(
            List.of("Hello RPGLE"),
            execute("DSPLY 'Hello RPGLE';")
        );
    }

    @Test
    void shouldDeclareAndDisplayInteger() {
        assertEquals(
            List.of("0"),
            execute("""
                DCL-S COUNT INT;
                DSPLY COUNT;
                """)
        );
    }

    @Test
    void shouldExecuteVariableAssignment() {
        assertEquals(
            List.of("25"),
            execute("""
                DCL-S COUNT INT;
                COUNT = 25;
                DSPLY COUNT;
                """)
        );
    }

    @Test
    void shouldEvaluateArithmeticExpressions() {
        assertEquals(
            List.of("20"),
            execute("""
                DCL-S RESULT INT;
                RESULT = 10 + 5 * 2;
                DSPLY RESULT;
                """)
        );
    }

    @Test
    void shouldEvaluateParenthesizedExpressions() {
        assertEquals(
            List.of("30"),
            execute("""
                DCL-S RESULT INT;
                RESULT = (10 + 5) * 2;
                DSPLY RESULT;
                """)
        );
    }

    @Test
    void shouldExecuteIfTrueBranch() {
        assertEquals(
            List.of("PASSED"),
            execute("""
                DCL-S SCORE INT;
                SCORE = 80;

                IF SCORE >= 40;
                    DSPLY 'PASSED';
                ELSE;
                    DSPLY 'FAILED';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldExecuteElseBranch() {
        assertEquals(
            List.of("FAILED"),
            execute("""
                DCL-S SCORE INT;
                SCORE = 20;

                IF SCORE >= 40;
                    DSPLY 'PASSED';
                ELSE;
                    DSPLY 'FAILED';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldExecuteDoWhileLoop() {
        assertEquals(
            List.of("1", "2", "3"),
            execute("""
                DCL-S COUNT INT;

                DOW COUNT < 3;
                    COUNT = COUNT + 1;
                    DSPLY COUNT;
                ENDDO;
                """)
        );
    }

    @Test
    void shouldExecuteNestedControlFlow() {
        assertEquals(
            List.of("VALID"),
            execute("""
                DCL-S COUNT INT;
                COUNT = 2;

                DOW COUNT < 3;
                    IF COUNT = 2;
                        DSPLY 'VALID';
                    ENDIF;

                    COUNT = COUNT + 1;
                ENDDO;
                """)
        );
    }

    @Test
    void shouldRejectDivisionByZero() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY 10 / 0;")
        );
    }

    @Test
    void shouldRejectUndefinedVariable() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY UNKNOWN;")
        );
    }

    @Test
    void shouldStopInfiniteLoop() {
        Program program = new Parser(
            new Lexer("""
                DCL-S COUNT INT;
                DOW COUNT >= 0;
                    COUNT = COUNT + 1;
                ENDDO;
                """).tokenize()
        ).parseProgram();

        Interpreter interpreter =
            new Interpreter(new Environment(), 5);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> interpreter.execute(program)
        );

        assertTrue(
            exception.getMessage().contains("iteration limit")
        );
    }


    @Test
    void shouldResetVariablesBetweenExecutions() {
        Interpreter interpreter = new Interpreter();

        Program firstProgram = new Parser(
            new Lexer("""
                DCL-S COUNT INT;
                COUNT = 25;
                DSPLY COUNT;
                """).tokenize()
        ).parseProgram();

        Program secondProgram = new Parser(
            new Lexer("""
                DCL-S COUNT INT;
                DSPLY COUNT;
                """).tokenize()
        ).parseProgram();

        assertEquals(
            List.of("25"),
            interpreter.execute(firstProgram)
        );

        assertEquals(
            List.of("0"),
            interpreter.execute(secondProgram)
        );

        assertEquals(0, interpreter.getEnvironment().get("COUNT"));
    }

    @Test
    void shouldNotRetainVariablesFromPreviousExecution() {
        Interpreter interpreter = new Interpreter();

        Program firstProgram = new Parser(
            new Lexer("""
                DCL-S COUNT INT;
                COUNT = 50;
                """).tokenize()
        ).parseProgram();

        Program secondProgram = new Parser(
            new Lexer("DSPLY COUNT;").tokenize()
        ).parseProgram();

        interpreter.execute(firstProgram);

        assertThrows(
            RuntimeException.class,
            () -> interpreter.execute(secondProgram)
        );
    }

    @Test
    void shouldStartFreshExecutionAfterPreviousExecutionFails() {
        Interpreter interpreter = new Interpreter();

        Program failingProgram = new Parser(
            new Lexer("DSPLY UNKNOWN;").tokenize()
        ).parseProgram();

        Program validProgram = new Parser(
            new Lexer("""
                DCL-S COUNT INT;
                DSPLY COUNT;
                """).tokenize()
        ).parseProgram();

        assertThrows(
            RuntimeException.class,
            () -> interpreter.execute(failingProgram)
        );

        assertEquals(
            List.of("0"),
            interpreter.execute(validProgram)
        );
    }


    @Test
    void shouldPadDefaultCharValueToDeclaredLength() {
        assertEquals(
            List.of("     "),
            execute("""
                DCL-S NAME CHAR(5);
                DSPLY NAME;
                """)
        );
    }

    @Test
    void shouldPadCharInitializerToDeclaredLength() {
        assertEquals(
            List.of("ABC  "),
            execute("""
                DCL-S NAME CHAR(5) INZ('ABC');
                DSPLY NAME;
                """)
        );
    }

    @Test
    void shouldPadCharAssignmentToDeclaredLength() {
        assertEquals(
            List.of("XY   "),
            execute("""
                DCL-S NAME CHAR(5);
                NAME = 'XY';
                DSPLY NAME;
                """)
        );
    }

    @Test
    void shouldNotPadVarcharValue() {
        assertEquals(
            List.of("ABC"),
            execute("""
                DCL-S NAME VARCHAR(5) INZ('ABC');
                DSPLY NAME;
                """)
        );
    }

    @Test
    void shouldRejectStringLongerThanDeclaredLength() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-S NAME VARCHAR(5);
                NAME = 'TOOLONG';
                """)
        );
    }

    @Test
    void shouldPreserveExactDecimalAddition() {
        assertEquals(
            List.of("0.3"),
            execute("DSPLY 0.1 + 0.2;")
        );
    }

    @Test
    void shouldPreserveExactDecimalMultiplication() {
        assertEquals(
            List.of("0.02"),
            execute("DSPLY 0.1 * 0.2;")
        );
    }

    @Test
    void shouldCompareDecimalValuesCorrectly() {
        assertEquals(
            List.of("TRUE"),
            execute("""
                IF 0.1 + 0.2 = 0.3;
                    DSPLY 'TRUE';
                ELSE;
                    DSPLY 'FALSE';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldPerformDecimalDivision() {
        assertEquals(
            List.of("0.5"),
            execute("DSPLY 1.0 / 2.0;")
        );
    }

    @Test
    void shouldExecutePackedDeclarationWithDefaultValue() {
        assertEquals(
            List.of("0"),
            execute("""
                DCL-S AMOUNT PACKED(7:2);
                DSPLY AMOUNT;
                """)
        );
    }

    @Test
    void shouldInitializeAndDisplayPackedDecimal() {
        assertEquals(
            List.of("123.45"),
            execute("""
                DCL-S AMOUNT PACKED(7:2) INZ(123.45);
                DSPLY AMOUNT;
                """)
        );
    }

    @Test
    void shouldExecuteZonedDecimalArithmetic() {
        assertEquals(
            List.of("12.75"),
            execute("""
                DCL-S RATE ZONED(7:2);
                RATE = 10.25 + 2.50;
                DSPLY RATE;
                """)
        );
    }

    @Test
    void shouldRejectPackedPrecisionOverflow() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-S AMOUNT PACKED(5:2);
                AMOUNT = 1234.56;
                """)
        );
    }

    @Test
    void shouldRejectZonedScaleOverflow() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-S RATE ZONED(7:2);
                RATE = 1.234;
                """)
        );
    }

    // Logical operator tests

    @Test
    void shouldEvaluateLogicalAnd() {
        assertEquals(
            List.of("TRUE"),
            execute("""
                IF 1 = 1 AND 2 = 2;
                    DSPLY 'TRUE';
                ELSE;
                    DSPLY 'FALSE';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldEvaluateLogicalOr() {
        assertEquals(
            List.of("TRUE"),
            execute("""
                IF 1 = 2 OR 2 = 2;
                    DSPLY 'TRUE';
                ELSE;
                    DSPLY 'FALSE';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldEvaluateLogicalNot() {
        assertEquals(
            List.of("TRUE"),
            execute("""
                IF NOT (1 = 2);
                    DSPLY 'TRUE';
                ELSE;
                    DSPLY 'FALSE';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldGiveAndHigherPrecedenceThanOr() {
        assertEquals(
            List.of("TRUE"),
            execute("""
                IF 1 = 1 OR 1 = 2 AND 2 = 3;
                    DSPLY 'TRUE';
                ELSE;
                    DSPLY 'FALSE';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldRespectParenthesesInLogicalExpressions() {
        assertEquals(
            List.of("FALSE"),
            execute("""
                IF (1 = 1 OR 1 = 2) AND 2 = 3;
                    DSPLY 'TRUE';
                ELSE;
                    DSPLY 'FALSE';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldShortCircuitAndWhenLeftOperandIsFalse() {
        assertEquals(
            List.of("SAFE"),
            execute("""
                IF 1 = 2 AND UNKNOWN = 1;
                    DSPLY 'UNSAFE';
                ELSE;
                    DSPLY 'SAFE';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldShortCircuitOrWhenLeftOperandIsTrue() {
        assertEquals(
            List.of("SAFE"),
            execute("""
                IF 1 = 1 OR UNKNOWN = 1;
                    DSPLY 'SAFE';
                ELSE;
                    DSPLY 'UNSAFE';
                ENDIF;
                """)
        );
    }

    @Test
    void shouldRejectNonBooleanLogicalOperands() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                IF 1 AND 2;
                    DSPLY 'INVALID';
                ENDIF;
                """)
        );
    }
}
