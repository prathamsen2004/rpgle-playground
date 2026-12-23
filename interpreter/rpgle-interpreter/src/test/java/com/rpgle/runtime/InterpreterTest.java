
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
    void shouldStopExecutionWhenInlrIsOn() {
        assertEquals(List.of("BEFORE"), execute("""
            DSPLY 'BEFORE';
            *INLR = *ON;
            DSPLY 'AFTER';
            """));
    }

    @Test
    void shouldContinueExecutionWhenInlrIsOff() {
        assertEquals(List.of("BEFORE", "AFTER"), execute("""
            DSPLY 'BEFORE';
            *INLR = *OFF;
            DSPLY 'AFTER';
            """));
    }

    @Test
    void shouldStopCompleteProgramWhenInlrIsOnInsideIf() {
        assertEquals(List.of("BEFORE"), execute("""
            DSPLY 'BEFORE';
            IF 1 = 1;
                *INLR = *ON;
            ENDIF;
            DSPLY 'AFTER';
            """));
    }

    @Test
    void shouldStopCompleteProgramWhenInlrIsOnInsideProcedure() {
        assertEquals(List.of("BEFORE"), execute("""
            DCL-PROC STOPPROGRAM;
                *INLR = *ON;
            END-PROC;

            DSPLY 'BEFORE';
            STOPPROGRAM();
            DSPLY 'AFTER';
            """));
    }
    @Test
    void shouldStopCompleteProgramWhenInlrIsOnInsideDoWhile() {
        assertEquals(List.of("BEFORE"), execute("""
            DSPLY 'BEFORE';

            DCL-S COUNT INT;
            DOW COUNT < 3;
                *INLR = *ON;
                COUNT = COUNT + 1;
            ENDDO;

            DSPLY 'AFTER';
            """));
    }

    @Test
    void shouldStartFreshExecutionAfterInlrTermination() {
        Interpreter interpreter = new Interpreter();

        Program firstProgram = new Parser(
            new Lexer("""
                DSPLY 'FIRST';
                *INLR = *ON;
                DSPLY 'SHOULD NOT DISPLAY';
                """).tokenize()
        ).parseProgram();

        Program secondProgram = new Parser(
            new Lexer("""
                DSPLY 'SECOND';
                """).tokenize()
        ).parseProgram();

        assertEquals(List.of("FIRST"), interpreter.execute(firstProgram));
        assertEquals(List.of("SECOND"), interpreter.execute(secondProgram));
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
    void shouldEnforceOutputLineLimit() {
        Program program = new Parser(
            new Lexer("""
                DSPLY 'ONE';
                DSPLY 'TWO';
                DSPLY 'THREE';
                """).tokenize()
        ).parseProgram();

        Interpreter interpreter =
            new Interpreter(new Environment(), 100_000, 100, 2, 100);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> interpreter.execute(program)
        );

        assertTrue(exception.getMessage().contains("Output line limit"));
    }

    @Test
    void shouldEnforceOutputCharacterLimit() {
        Program program = new Parser(
            new Lexer("""
                DSPLY '123456';
                DSPLY '78901';
                """).tokenize()
        ).parseProgram();

        Interpreter interpreter =
            new Interpreter(new Environment(), 100_000, 100, 10, 10);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> interpreter.execute(program)
        );

        assertTrue(exception.getMessage().contains("Output character limit"));
    }

    @Test
    void shouldAllowOutputAtExactLimits() {
        Program program = new Parser(
            new Lexer("""
                DSPLY '12345';
                DSPLY '67890';
                """).tokenize()
        ).parseProgram();

        Interpreter interpreter =
            new Interpreter(new Environment(), 100_000, 100, 2, 10);

        assertEquals(
            List.of("12345", "67890"),
            interpreter.execute(program)
        );
    }

    @Test
    void shouldEnforceExecutionTimeLimit() {
        StringBuilder source = new StringBuilder();

        for (int i = 0; i < 5_000; i++) {
            source.append("DSPLY 'TIMEOUT TEST';\n");
        }

        Program program = new Parser(
            new Lexer(source.toString()).tokenize()
        ).parseProgram();

        Interpreter interpreter =
            new Interpreter(new Environment(), 100_000, 100, 100_000, 1_000_000, 1);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> interpreter.execute(program)
        );

        assertTrue(exception.getMessage().contains("Execution time limit"));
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

    // Procedure execution tests

    @Test
    void shouldExecuteProcedureCall() {
        assertEquals(
            List.of("Hello from procedure"),
            execute("""
                DCL-PROC GREET;
                    DSPLY 'Hello from procedure';
                END-PROC;

                GREET();
                """)
        );
    }

    @Test
    void shouldCallProcedureDeclaredAfterCall() {
        assertEquals(
            List.of("LATE CALL"),
            execute("""
                GREET();

                DCL-PROC GREET;
                    DSPLY 'LATE CALL';
                END-PROC;
                """)
        );
    }

    @Test
    void shouldAccessAndUpdateParentVariableFromProcedure() {
        assertEquals(
            List.of("6"),
            execute("""
                DCL-S COUNT INT;
                COUNT = 5;

                DCL-PROC INCREMENT;
                    COUNT = COUNT + 1;
                END-PROC;

                INCREMENT();
                DSPLY COUNT;
                """)
        );
    }

    @Test
    void shouldKeepProcedureLocalVariablesOutOfMainScope() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-PROC LOCAL_WORK;
                    DCL-S LOCAL_COUNT INT;
                    LOCAL_COUNT = 10;
                END-PROC;

                LOCAL_WORK();
                DSPLY LOCAL_COUNT;
                """)
        );
    }

    @Test
    void shouldExecuteNestedProcedureCalls() {
        assertEquals(
            List.of("INNER EXECUTED"),
            execute("""
                DCL-PROC INNER_PROC;
                    DSPLY 'INNER EXECUTED';
                END-PROC;

                DCL-PROC OUTER_PROC;
                    INNER_PROC();
                END-PROC;

                OUTER_PROC();
                """)
        );
    }
    @Test
    void shouldRejectUndefinedProcedure() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                UNKNOWN_PROC();
                """)
        );
    }

    @Test
    void shouldRejectDuplicateProcedureNamesRegardlessOfCase() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-PROC GREET;
                    DSPLY 'FIRST';
                END-PROC;

                DCL-PROC greet;
                    DSPLY 'SECOND';
                END-PROC;
                """)
        );
    }

    @Test
    void shouldRestoreEnvironmentAfterProcedureFails() {
        Interpreter interpreter = new Interpreter();

        Program program = new Parser(
            new Lexer("""
                DCL-S COUNT INT;
                COUNT = 5;

                DCL-PROC FAIL_PROC;
                    DSPLY UNKNOWN_VARIABLE;
                END-PROC;

                FAIL_PROC();
                """).tokenize()
        ).parseProgram();

        assertThrows(
            RuntimeException.class,
            () -> interpreter.execute(program)
        );

        assertEquals(5, interpreter.getEnvironment().get("COUNT"));
    }

    @Test
    void shouldCallProcedureRegardlessOfCase() {
        assertEquals(
            List.of("CASE INSENSITIVE"),
            execute("""
                DCL-PROC greet;
                    DSPLY 'CASE INSENSITIVE';
                END-PROC;

                GREET();
                """)
        );
    }

    @Test
    void shouldPassSingleArgumentToProcedure() {
        assertEquals(
            List.of("PRATHAM" + " ".repeat(13)),
            execute("""
                DCL-PROC GREET;
                    DCL-PI GREET;
                        NAME CHAR(20);
                    END-PI;

                    DSPLY NAME;
                END-PROC;

                GREET('PRATHAM');
                """)
        );
    }

    @Test
    void shouldPassMultipleArgumentsToProcedure() {
        assertEquals(
            List.of("PRATHAM" + " ".repeat(13), "25"),
            execute("""
                DCL-S USER_NAME CHAR(20);
                USER_NAME = 'PRATHAM';

                DCL-PROC SHOW_USER;
                    DCL-PI SHOW_USER;
                        NAME CHAR(20);
                        AGE INT;
                    END-PI;

                    DSPLY NAME;
                    DSPLY AGE;
                END-PROC;

                SHOW_USER(USER_NAME, 25);
                """)
        );
    }

    @Test
    void shouldRejectFewerProcedureArguments() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-PROC SHOW_USER;
                    DCL-PI SHOW_USER;
                        NAME CHAR(20);
                        AGE INT;
                    END-PI;
                END-PROC;

                SHOW_USER('PRATHAM');
                """)
        );
    }

    @Test
    void shouldRejectExtraProcedureArguments() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-PROC GREET;
                    DCL-PI GREET;
                        NAME CHAR(20);
                    END-PI;
                END-PROC;

                GREET('PRATHAM', 25);
                """)
        );
    }
    @Test
    void shouldRejectWrongTypeProcedureArgument() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-PROC PROCESS_NUMBER;
                    DCL-PI PROCESS_NUMBER;
                        VALUE INT;
                    END-PI;

                    DSPLY VALUE;
                END-PROC;

                PROCESS_NUMBER('NOT A NUMBER');
                """)
        );
    }

    @Test
    void shouldKeepCallerVariableUnchangedWhenParameterIsShadowed() {
        assertEquals(
            List.of("200", "100"),
            execute("""
                DCL-S COUNT INT;
                COUNT = 100;

                DCL-PROC CHANGE_COUNT;
                    DCL-PI CHANGE_COUNT;
                        COUNT INT;
                    END-PI;

                    COUNT = 200;
                    DSPLY COUNT;
                END-PROC;

                CHANGE_COUNT(50);
                DSPLY COUNT;
                """)
        );
    }

    @Test
    void shouldPassOuterProcedureParameterToNestedProcedure() {
        assertEquals(
            List.of("42"),
            execute("""
                DCL-PROC INNER_PROC;
                    DCL-PI INNER_PROC;
                        VALUE INT;
                    END-PI;

                    DSPLY VALUE;
                END-PROC;

                DCL-PROC OUTER_PROC;
                    DCL-PI OUTER_PROC;
                        NUMBER INT;
                    END-PI;

                    INNER_PROC(NUMBER);
                END-PROC;

                OUTER_PROC(42);
                """)
        );
    }
    @Test
    void shouldReturnFromProcedureBeforeExecutingNextStatement() {
        assertEquals(
            List.of("10"),
            execute("""
                DCL-PROC TEST_PROC;
                    DSPLY 10;
                    RETURN;
                    DSPLY 20;
                END-PROC;

                TEST_PROC();
                """)
        );
    }

    @Test
    void shouldReturnOnlyFromNestedProcedure() {
        assertEquals(
            List.of("10", "1", "20"),
            execute("""
                DCL-PROC INNER_PROC;
                    DSPLY 1;
                    RETURN;
                    DSPLY 2;
                END-PROC;

                DCL-PROC OUTER_PROC;
                    DSPLY 10;
                    INNER_PROC();
                    DSPLY 20;
                    RETURN;
                    DSPLY 30;
                END-PROC;

                OUTER_PROC();
                """)
        );
    }

    @Test
    void shouldReturnFromProcedureWhenReturnIsInsideIf() {
        assertEquals(
            List.of("10", "20"),
            execute("""
                DCL-PROC CHECK_VALUE;
                    DCL-S SCORE INT INZ(50);

                    DSPLY 10;

                    IF SCORE >= 40;
                        RETURN;
                    ENDIF;

                    DSPLY 30;
                END-PROC;

                CHECK_VALUE();
                DSPLY 20;
                """)
        );
    }

    @Test
    void shouldReturnFromProcedureWhenReturnIsInsideDoWhile() {
        assertEquals(
            List.of("10", "20"),
            execute("""
                DCL-PROC PROCESS_LOOP;
                    DCL-S COUNT INT INZ(0);

                    DOW COUNT < 3;
                        COUNT = COUNT + 1;
                        DSPLY 10;
                        RETURN;
                        DSPLY 30;
                    ENDDO;

                    DSPLY 40;
                END-PROC;

                PROCESS_LOOP();
                DSPLY 20;
                """)
        );
    }

    @Test
    void shouldRestoreCallerEnvironmentAfterProcedureReturns() {
        Interpreter interpreter = new Interpreter();

        Program program = new Parser(
            new Lexer("""
                DCL-S COUNT INT;
                COUNT = 5;

                DCL-PROC RETURN_PROC;
                    RETURN;
                    DSPLY 99;
                END-PROC;

                RETURN_PROC();
                DSPLY COUNT;
                """).tokenize()
        ).parseProgram();

        List<String> output = interpreter.execute(program);

        assertEquals(List.of("5"), output);
        assertEquals(5, interpreter.getEnvironment().get("COUNT"));
    }

    @Test
    void shouldReturnTypedValueFromProcedure() {
        assertEquals(
            List.of("30"),
            execute("""
                DCL-PROC ADD_NUMBERS;
                    DCL-PI ADD_NUMBERS INT(10);
                        A INT;
                        B INT;
                    END-PI;

                    RETURN A + B;
                END-PROC;

                DCL-S RESULT INT;
                RESULT = ADD_NUMBERS(10, 20);
                DSPLY RESULT;
                """)
        );
    }

    @Test
    void shouldUseProcedureCallInsideAnotherProcedureExpression() {
        assertEquals(
            List.of("30"),
            execute("""
                DCL-PROC ADD_NUMBERS;
                    DCL-PI ADD_NUMBERS INT(10);
                        A INT;
                        B INT;
                    END-PI;

                    RETURN A + B;
                END-PROC;

                DCL-PROC DOUBLE_VALUE;
                    DCL-PI DOUBLE_VALUE INT(10);
                        VALUE INT;
                    END-PI;

                    RETURN ADD_NUMBERS(VALUE, VALUE);
                END-PROC;

                DCL-S RESULT INT;
                RESULT = DOUBLE_VALUE(15);
                DSPLY RESULT;
                """)
        );
    }

    @Test
    void shouldRejectReturnValueWithWrongType() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-PROC INVALID_RESULT;
                    DCL-PI INVALID_RESULT INT(10);
                    END-PI;

                    RETURN 'INVALID';
                END-PROC;

                DCL-S RESULT INT;
                RESULT = INVALID_RESULT();
                """)
        );
    }

    @Test
    void shouldRejectTypedProcedureWithoutReturn() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-PROC MISSING_RETURN;
                    DCL-PI MISSING_RETURN INT(10);
                    END-PI;

                    DSPLY 10;
                END-PROC;

                DCL-S RESULT INT;
                RESULT = MISSING_RETURN();
                """)
        );
    }

    @Test
    void shouldRejectBareReturnFromTypedProcedure() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-PROC EMPTY_RETURN;
                    DCL-PI EMPTY_RETURN INT(10);
                    END-PI;

                    RETURN;
                END-PROC;

                DCL-S RESULT INT;
                RESULT = EMPTY_RETURN();
                """)
        );
    }

    @Test
    void shouldRejectValueReturnFromVoidProcedure() {
        assertThrows(
            RuntimeException.class,
            () -> execute("""
                DCL-PROC VOID_PROCEDURE;
                    DCL-PI VOID_PROCEDURE;
                    END-PI;

                    RETURN 100;
                END-PROC;

                VOID_PROCEDURE();
                """)
        );
    }

    @Test
    void shouldExecuteBasicStringBuiltInFunctions() {
        assertEquals(
            List.of("5", "HELLO", "hello"),
            execute("""
                DSPLY %LEN('HELLO');
                DSPLY %UPPER('hello');
                DSPLY %LOWER('HELLO');
                """)
        );
    }

    @Test
    void shouldTrimLeadingAndTrailingSpaces() {
        assertEquals(
            List.of("HELLO", "HELLO   ", "   HELLO"),
            execute("""
                DSPLY %TRIM('   HELLO   ');
                DSPLY %TRIML('   HELLO   ');
                DSPLY %TRIMR('   HELLO   ');
                """)
        );
    }

    @Test
    void shouldHandleEmptyAndWhitespaceOnlyStrings() {
        assertEquals(
            List.of("0", "", "", ""),
            execute("""
                DSPLY %LEN('');
                DSPLY %TRIM('     ');
                DSPLY %TRIML('     ');
                DSPLY %TRIMR('     ');
                """)
        );
    }

    @Test
    void shouldExecuteNestedBuiltInFunctions() {
        assertEquals(
            List.of("HELLO"),
            execute("DSPLY %UPPER(%TRIM('  hello  '));")
        );
    }

    @Test
    void shouldRejectNonStringBuiltInFunctionArgument() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY %LEN(123);")
        );
    }

    @Test
    void shouldRejectIncorrectBuiltInFunctionArgumentCount() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY %LEN();")
        );
    }

    @Test
    void shouldExecuteSubstBuiltInFunction() {
        assertEquals(
            List.of("ELL", "ELLO", "HELLO"),
            execute("""
                DSPLY %SUBST('HELLO':2:3);
                DSPLY %SUBST('HELLO':2);
                DSPLY %SUBST('HELLO':1:5);
                """)
        );
    }

    @Test
    void shouldExecuteScanBuiltInFunction() {
        assertEquals(
            List.of("3", "1", "0"),
            execute("""
                DSPLY %SCAN('LL':'HELLO');
                DSPLY %SCAN('HE':'HELLO');
                DSPLY %SCAN('XY':'HELLO');
                """)
        );
    }

    @Test
    void shouldExecuteScanWithStartAndLength() {
        assertEquals(
            List.of("4", "0"),
            execute("""
                DSPLY %SCAN('LO':'HELLO':2:4);
                DSPLY %SCAN('HE':'HELLO':2:4);
                """)
        );
    }

    @Test
    void shouldExecuteReplaceBuiltInFunction() {
        assertEquals(
            List.of("HXYLO", "HXYLO", "XYLLO"),
            execute("""
                DSPLY %REPLACE('XY':'HELLO':2:2);
                DSPLY %REPLACE('XY':'HELLO':2);
                DSPLY %REPLACE('XY':'HELLO':1:2);
                """)
        );
    }

    @Test
    void shouldExecuteConcatBuiltInFunction() {
        assertEquals(
            List.of("A-B-C", "ABC", "A::B"),
            execute("""
                DSPLY %CONCAT('-':'A':'B':'C');
                DSPLY %CONCAT('':'A':'B':'C');
                DSPLY %CONCAT('::':'A':'B');
                """)
        );
    }

    @Test
    void shouldExecuteNestedStringBuiltInFunctions() {
        assertEquals(
            List.of("HELLO", "HXYLO"),
            execute("""
                DSPLY %UPPER(%SUBST('hello':1:5));
                DSPLY %REPLACE('XY':'HELLO':2:2);
                """)
        );
    }

    @Test
    void shouldRejectInvalidSubstArguments() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY %SUBST('HELLO':0:2);")
        );

        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY %SUBST('HELLO':2:10);")
        );
    }

    @Test
    void shouldRejectInvalidScanArguments() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY %SCAN('H':'HELLO':0);")
        );
    }

    @Test
    void shouldRejectInvalidReplaceArguments() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY %REPLACE('XY':'HELLO':2:10);")
        );
    }

    @Test
    void shouldRejectInsufficientConcatArguments() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY %CONCAT('-':'A');")
        );
    }

    @Test
    void shouldExecuteCatFunction() {
        assertEquals(
            List.of("HELLO WORLD", "AB", ""),
            execute("""
                DSPLY CAT('HELLO ':'WORLD');
                DSPLY CAT('A':'B');
                DSPLY CAT('':'');
                """)
        );
    }

    @Test
    void shouldExecuteCheckFunction() {
        assertEquals(
            List.of("2", "0", "1"),
            execute("""
                DSPLY CHECK('ABC':'A1B2C');
                DSPLY CHECK('ABC':'ABC');
                DSPLY CHECK('':'XYZ');
                """)
        );
    }

    @Test
    void shouldExecuteCheckrFunction() {
        assertEquals(
            List.of("4", "0", "3"),
            execute("""
                DSPLY CHECKR('ABC':'A1B2C');
                DSPLY CHECKR('ABC':'ABC');
                DSPLY CHECKR('':'XYZ');
                """)
        );
    }

    @Test
    void shouldExecuteStringScanFunction() {
        assertEquals(
            List.of("3", "1", "0", "1"),
            execute("""
                DSPLY SCAN('B2':'A1B2C');
                DSPLY SCAN('A':'A1B2C');
                DSPLY SCAN('XY':'A1B2C');
                DSPLY SCAN('':'A1B2C');
                """)
        );
    }

    @Test
    void shouldRejectInvalidStringOperationArguments() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY CAT('A');")
        );

        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY CHECK('A');")
        );

        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY CHECKR('A':'B':'C');")
        );

        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY SCAN('A');")
        );
    }

    @Test
    void shouldRejectNonStringArgumentsForStringOperations() {
        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY CAT(10:'A');")
        );

        assertThrows(
            RuntimeException.class,
            () -> execute("DSPLY CHECK('A':10);")
        );
    }

    @Test
    void shouldRejectExcessiveProcedureRecursion() {
        Program program = new Parser(
            new Lexer("""
                DCL-PROC RECURSE;
                    RECURSE();
                END-PROC;

                RECURSE();
                """).tokenize()
        ).parseProgram();

        Interpreter interpreter = new Interpreter(
            new Environment(),
            100_000,
            3
        );

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> interpreter.execute(program)
        );

        assertTrue(exception.getMessage().contains(
            "Maximum procedure call depth exceeded: 3"
        ));
    }
}
