
package com.rpgle.parser;

import com.rpgle.ast.Program;
import com.rpgle.ast.expression.BinaryExpression;
import com.rpgle.ast.expression.BuiltInFunctionExpression;
import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.ast.statement.AssignmentStatement;
import com.rpgle.ast.statement.DisplayStatement;
import com.rpgle.ast.statement.DoWhileStatement;
import com.rpgle.ast.statement.IfStatement;
import com.rpgle.ast.statement.VariableDeclarationStatement;
import com.rpgle.errors.ParseException;
import com.rpgle.lexer.Lexer;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    private Program parse(String source) {
        List<Token> tokens = new Lexer(source).tokenize();
        return new Parser(tokens).parseProgram();
    }

    private AssignmentStatement assignment(String source) {
        Program program = parse(source);

        return assertInstanceOf(
            AssignmentStatement.class,
            program.getStatements().get(0)
        );
    }

    // Variable declaration and assignment tests

    @Test
    void shouldParseVariableDeclaration() {
        Program program = parse("DCL-S AGE INT;");

        assertEquals(1, program.getStatements().size());
    }

    @Test
    void shouldParseIntegerAssignment() {
        AssignmentStatement statement =
            assignment("AGE = 25;");

        assertInstanceOf(
            LiteralExpression.class,
            statement.getValue()
        );
    }

    @Test
    void shouldParseDecimalAssignment() {
        AssignmentStatement statement =
            assignment("PRICE = 99.50;");

        assertInstanceOf(
            LiteralExpression.class,
            statement.getValue()
        );
    }

    @Test
    void shouldParseStringAssignment() {
        AssignmentStatement statement =
            assignment("NAME = 'Pratham';");

        assertInstanceOf(
            LiteralExpression.class,
            statement.getValue()
        );
    }

    @Test
    void shouldParseVariableAssignment() {
        AssignmentStatement statement =
            assignment("AGE = OLDAGE;");

        assertNotNull(statement.getValue());
    }

    @Test
    void shouldThrowErrorWhenSemicolonIsMissing() {
        assertThrows(
            ParseException.class,
            () -> parse("AGE = 25")
        );
    }

    // Arithmetic expression tests

    @Test
    void shouldRespectMultiplicationPrecedence() {
        AssignmentStatement statement =
            assignment("RESULT = 10 + 5 * 2;");

        BinaryExpression root =
            assertInstanceOf(
                BinaryExpression.class,
                statement.getValue()
            );

        assertEquals(
            TokenType.PLUS,
            root.getOperator().getType()
        );

        assertInstanceOf(
            BinaryExpression.class,
            root.getRight()
        );
    }

    @Test
    void shouldParseParenthesizedExpression() {
        AssignmentStatement statement =
            assignment("RESULT = (10 + 5) * 2;");

        assertInstanceOf(
            BinaryExpression.class,
            statement.getValue()
        );
    }

    @Test
    void shouldParseDivisionAndSubtraction() {
        AssignmentStatement statement =
            assignment("RESULT = 20 / 5 - 2;");

        assertInstanceOf(
            BinaryExpression.class,
            statement.getValue()
        );
    }

    @Test
    void shouldParseUnaryMinus() {
        AssignmentStatement statement =
            assignment("RESULT = -10;");

        assertNotNull(statement.getValue());
    }

    // Comparison operator tests

    @Test
    void shouldParseGreaterThanComparison() {
        assertComparisonOperator(
            "RESULT = AGE > 18;",
            TokenType.GREATER_THAN
        );
    }

    @Test
    void shouldParseLessThanComparison() {
        assertComparisonOperator(
            "RESULT = AGE < 18;",
            TokenType.LESS_THAN
        );
    }

    @Test
    void shouldParseGreaterThanOrEqualComparison() {
        assertComparisonOperator(
            "RESULT = AGE >= 18;",
            TokenType.GREATER_THAN_OR_EQUAL
        );
    }

    @Test
    void shouldParseLessThanOrEqualComparison() {
        assertComparisonOperator(
            "RESULT = AGE <= 18;",
            TokenType.LESS_THAN_OR_EQUAL
        );
    }

    @Test
    void shouldParseEqualComparison() {
        assertComparisonOperator(
            "RESULT = AGE = 18;",
            TokenType.ASSIGN
        );
    }

    @Test
    void shouldParseNotEqualComparison() {
        assertComparisonOperator(
            "RESULT = AGE <> 18;",
            TokenType.NOT_EQUAL
        );
    }

    @Test
    void shouldParseArithmeticInsideComparison() {
        AssignmentStatement statement =
            assignment("RESULT = AGE + 5 > 18;");

        BinaryExpression comparison =
            assertInstanceOf(
                BinaryExpression.class,
                statement.getValue()
            );

        assertEquals(
            TokenType.GREATER_THAN,
            comparison.getOperator().getType()
        );

        assertInstanceOf(
            BinaryExpression.class,
            comparison.getLeft()
        );
    }

    private void assertComparisonOperator(
            String source,
            TokenType expectedOperator
    ) {
        AssignmentStatement statement = assignment(source);

        BinaryExpression expression =
            assertInstanceOf(
                BinaryExpression.class,
                statement.getValue()
            );

        assertEquals(
            expectedOperator,
            expression.getOperator().getType()
        );
    }

    // DSPLY statement tests

    @Test
    void shouldParseDisplayStatement() {
        Program program = parse("DSPLY 'Hello World';");

        DisplayStatement statement =
            assertInstanceOf(
                DisplayStatement.class,
                program.getStatements().get(0)
            );

        LiteralExpression expression =
            assertInstanceOf(
                LiteralExpression.class,
                statement.getExpression()
            );

        assertEquals("Hello World", expression.getValue());
    }

    @Test
    void shouldParseDisplayVariable() {
        Program program = parse("DSPLY AGE;");

        DisplayStatement statement =
            assertInstanceOf(
                DisplayStatement.class,
                program.getStatements().get(0)
            );

        assertNotNull(statement.getExpression());
    }

    // IF statement tests

    @Test
    void shouldParseIfStatement() {
        Program program = parse(
            "IF AGE > 18;\n" +
            "    DSPLY 'Adult';\n" +
            "ENDIF;"
        );

        IfStatement statement =
            assertInstanceOf(
                IfStatement.class,
                program.getStatements().get(0)
            );

        assertNotNull(statement.getCondition());
        assertEquals(1, statement.getThenBranch().size());
        assertTrue(statement.getElseBranch().isEmpty());

        assertInstanceOf(
            DisplayStatement.class,
            statement.getThenBranch().get(0)
        );
    }

    @Test
    void shouldParseIfElseStatement() {
        Program program = parse(
            "IF AGE >= 18;\n" +
            "    DSPLY 'Adult';\n" +
            "ELSE;\n" +
            "    DSPLY 'Minor';\n" +
            "ENDIF;"
        );

        IfStatement statement =
            assertInstanceOf(
                IfStatement.class,
                program.getStatements().get(0)
            );

        assertEquals(1, statement.getThenBranch().size());
        assertEquals(1, statement.getElseBranch().size());
    }

    @Test
    void shouldParseNestedIfStatements() {
        Program program = parse(
            "IF AGE >= 18;\n" +
            "    IF AGE > 60;\n" +
            "        DSPLY 'Senior';\n" +
            "    ENDIF;\n" +
            "ENDIF;"
        );

        IfStatement outer =
            assertInstanceOf(
                IfStatement.class,
                program.getStatements().get(0)
            );

        IfStatement inner =
            assertInstanceOf(
                IfStatement.class,
                outer.getThenBranch().get(0)
            );

        assertEquals(1, inner.getThenBranch().size());
    }

    @Test
    void shouldThrowErrorWhenEndIfIsMissing() {
        assertThrows(
            ParseException.class,
            () -> parse(
                "IF AGE > 18;\n" +
                "    DSPLY 'Adult';"
            )
        );
    }

    // DOW loop tests

    @Test
    void shouldParseDoWhileStatement() {
        Program program = parse(
            "DOW COUNT < 5;\n" +
            "    COUNT = COUNT + 1;\n" +
            "ENDDO;"
        );

        DoWhileStatement statement =
            assertInstanceOf(
                DoWhileStatement.class,
                program.getStatements().get(0)
            );

        assertNotNull(statement.getCondition());
        assertEquals(1, statement.getBody().size());

        assertInstanceOf(
            AssignmentStatement.class,
            statement.getBody().get(0)
        );
    }

    @Test
    void shouldParseNestedDoWhileStatement() {
        Program program = parse(
            "DOW COUNT < 5;\n" +
            "    DOW INNER < 3;\n" +
            "        INNER = INNER + 1;\n" +
            "    ENDDO;\n" +
            "    COUNT = COUNT + 1;\n" +
            "ENDDO;"
        );

        DoWhileStatement outer =
            assertInstanceOf(
                DoWhileStatement.class,
                program.getStatements().get(0)
            );

        DoWhileStatement inner =
            assertInstanceOf(
                DoWhileStatement.class,
                outer.getBody().get(0)
            );

        assertEquals(2, outer.getBody().size());
        assertEquals(1, inner.getBody().size());
    }

    @Test
    void shouldThrowErrorWhenEndDoIsMissing() {
        assertThrows(
            ParseException.class,
            () -> parse(
                "DOW COUNT < 5;\n" +
                "    COUNT = COUNT + 1;"
            )
        );
    }

    // Invalid block terminator tests

    @Test
    void shouldRejectUnexpectedElse() {
        assertThrows(
            ParseException.class,
            () -> parse("ELSE;")
        );
    }

    private void assertComparisonOperator(
            String source,
            TokenType expectedOperator,
            boolean unused
    ) {
        // Reserved for future comparison test extensions.
        assertNotNull(source);
        assertNotNull(expectedOperator);
    }

    // Parameterized data type declaration tests

    @Test
    void shouldParseIntegerDeclarationWithLength() {
        Program program = parse("DCL-S AGE INT(10);");

        VariableDeclarationStatement statement =
            assertInstanceOf(
                VariableDeclarationStatement.class,
                program.getStatements().get(0)
            );

        assertEquals(10,
            statement.getDataTypeDescriptor().getLength());
    }

    @Test
    void shouldParseCharDeclarationWithLength() {
        VariableDeclarationStatement statement =
            assertInstanceOf(
                VariableDeclarationStatement.class,
                parse("DCL-S NAME CHAR(30);").getStatements().get(0)
            );

        assertEquals(30,
            statement.getDataTypeDescriptor().getLength());
    }

    @Test
    void shouldParseVarcharDeclarationWithLength() {
        VariableDeclarationStatement statement =
            assertInstanceOf(
                VariableDeclarationStatement.class,
                parse("DCL-S CITY VARCHAR(50);").getStatements().get(0)
            );

        assertEquals(50,
            statement.getDataTypeDescriptor().getLength());
    }

    @Test
    void shouldParsePackedDeclaration() {
        VariableDeclarationStatement statement =
            assertInstanceOf(
                VariableDeclarationStatement.class,
                parse("DCL-S SALARY PACKED(9:2);").getStatements().get(0)
            );

        assertEquals(9,
            statement.getDataTypeDescriptor().getPrecision());
        assertEquals(2,
            statement.getDataTypeDescriptor().getScale());
    }

    @Test
    void shouldParseZonedDeclaration() {
        VariableDeclarationStatement statement =
            assertInstanceOf(
                VariableDeclarationStatement.class,
                parse("DCL-S RATE ZONED(7:2);").getStatements().get(0)
            );

        assertEquals(7,
            statement.getDataTypeDescriptor().getPrecision());
        assertEquals(2,
            statement.getDataTypeDescriptor().getScale());
    }

    @Test
    void shouldParseDeclarationWithInitializer() {
        VariableDeclarationStatement statement =
            assertInstanceOf(
                VariableDeclarationStatement.class,
                parse("DCL-S COUNT INT(10) INZ(100);")
                    .getStatements().get(0)
            );

        assertTrue(statement.getInitializer().isPresent());

        LiteralExpression initializer =
            assertInstanceOf(
                LiteralExpression.class,
                statement.getInitializer().get()
            );

        assertEquals(100, initializer.getValue());
    }

    @Test
    void shouldParseStringInitializer() {
        VariableDeclarationStatement statement =
            assertInstanceOf(
                VariableDeclarationStatement.class,
                parse("DCL-S NAME CHAR(20) INZ('Pratham');")
                    .getStatements().get(0)
            );

        assertTrue(statement.getInitializer().isPresent());
    }

    @Test
    void shouldRejectPrecisionGreaterThan63() {
        assertThrows(
            ParseException.class,
            () -> parse("DCL-S AMOUNT PACKED(64:2);")
        );
    }

    @Test
    void shouldRejectScaleGreaterThanPrecision() {
        assertThrows(
            ParseException.class,
            () -> parse("DCL-S AMOUNT PACKED(5:6);")
        );
    }

    @Test
    void shouldRejectCharDeclarationWithoutLength() {
        assertThrows(
            ParseException.class,
            () -> parse("DCL-S NAME CHAR;")
        );
    }

    @Test
    void shouldRejectVarcharDeclarationWithoutLength() {
        assertThrows(
            ParseException.class,
            () -> parse("DCL-S CITY VARCHAR;")
        );
    }

    @Test
    void shouldRejectPackedDeclarationWithoutPrecision() {
        assertThrows(
            ParseException.class,
            () -> parse("DCL-S AMOUNT PACKED;")
        );
    }

    @Test
    void shouldRejectZonedDeclarationWithoutPrecision() {
        assertThrows(
            ParseException.class,
            () -> parse("DCL-S RATE ZONED;")
        );
    }

    @Test
    void shouldParseProcedureDeclaration() {
        Program program = parse("""
            DCL-PROC GREET;
                DSPLY 'Hello';
            END-PROC;
            """);

        assertEquals(1, program.getProcedures().size());
        assertEquals("GREET", program.getProcedures().get(0).getName());
        assertEquals(1, program.getProcedures().get(0).getBody().size());
    }

    @Test
    void shouldParseEmptyProcedure() {
        Program program = parse("""
            DCL-PROC GREET;
            END-PROC;
            """);

        assertEquals(1, program.getProcedures().size());
        assertTrue(program.getProcedures().get(0).getBody().isEmpty());
    }

    @Test
    void shouldParseProcedureCall() {
        Program program = parse("GREET();");

        assertEquals(1, program.getStatements().size());

        com.rpgle.ast.statement.ProcedureCallStatement call =
            assertInstanceOf(
                com.rpgle.ast.statement.ProcedureCallStatement.class,
                program.getStatements().get(0)
            );

        assertTrue(call.getArguments().isEmpty());
    }

    @Test
    void shouldParseProcedureCallWithMultipleArguments() {
        Program program = parse("GREET('Pratham', 25);");

        com.rpgle.ast.statement.ProcedureCallStatement call =
            assertInstanceOf(
                com.rpgle.ast.statement.ProcedureCallStatement.class,
                program.getStatements().get(0)
            );

        assertEquals(2, call.getArguments().size());

        assertEquals(
            "Pratham",
            ((LiteralExpression) call.getArguments().get(0)).getValue()
        );

        assertEquals(
            25,
            ((LiteralExpression) call.getArguments().get(1)).getValue()
        );
    }

    @Test
    void shouldRejectTrailingCommaInProcedureArguments() {
        assertThrows(
            ParseException.class,
            () -> parse("GREET('Pratham',);")
        );
    }
    @Test
    void shouldParseProcedureWithParameterInterface() {
        Program program = parse("""
            DCL-PROC GREET;
                DCL-PI GREET;
                    NAME CHAR(20);
                END-PI;
                DSPLY NAME;
            END-PROC;
            """);

        assertEquals(1, program.getProcedures().size());
        assertEquals(1, program.getProcedures().get(0).getParameters().size());
        assertEquals("NAME", program.getProcedures().get(0)
            .getParameters().get(0).getName().getLexeme());
        assertEquals(TokenType.CHAR, program.getProcedures().get(0)
            .getParameters().get(0).getDataType().getType());
        assertEquals(20, program.getProcedures().get(0)
            .getParameters().get(0).getDataType().getLength());
        assertEquals(1, program.getProcedures().get(0).getBody().size());
    }
    @Test
    void shouldRejectMismatchedProcedureInterfaceName() {
        assertThrows(
            ParseException.class,
            () -> parse("""
                DCL-PROC GREET;
                    DCL-PI OTHER;
                    END-PI;
                END-PROC;
                """)
        );
    }

    @Test
    void shouldRejectMissingEndPi() {
        assertThrows(
            ParseException.class,
            () -> parse("""
                DCL-PROC GREET;
                    DCL-PI GREET;
                        NAME CHAR(20);
                END-PROC;
                """)
        );
    }

    @Test
    void shouldRejectInvalidParameterDataType() {
        assertThrows(
            ParseException.class,
            () -> parse("""
                DCL-PROC GREET;
                    DCL-PI GREET;
                        NAME UNKNOWN;
                    END-PI;
                END-PROC;
                """)
        );
    }

    @Test
    void shouldParseMultipleProcedureParameters() {
        Program program = parse("""
            DCL-PROC GREET;
                DCL-PI GREET;
                    NAME CHAR(20);
                    AGE INT(10);
                END-PI;
            END-PROC;
            """);

        assertEquals(
            2,
            program.getProcedures().get(0).getParameters().size()
        );
    }

    @Test
    void shouldParseEmptyProcedureParameterInterface() {
        Program program = parse("""
            DCL-PROC GREET;
                DCL-PI GREET;
                END-PI;
            END-PROC;
            """);

        assertTrue(
            program.getProcedures().get(0).getParameters().isEmpty()
        );
    }

    @Test
    void shouldRejectReturnOutsideProcedure() {
        assertThrows(
            ParseException.class,
            () -> parse("RETURN;")
        );
    }

    @Test
    void shouldParseLenBuiltInFunction() {
        AssignmentStatement statement =
            assignment("RESULT = %LEN('HELLO');");

        BuiltInFunctionExpression function =
            assertInstanceOf(
                BuiltInFunctionExpression.class,
                statement.getValue()
            );

        assertEquals("%LEN", function.getFunctionName());
        assertEquals(1, function.getArguments().size());
        assertInstanceOf(
            LiteralExpression.class,
            function.getArguments().get(0)
        );
    }

    @Test
    void shouldParseColonSeparatedBuiltInFunctionArguments() {
        AssignmentStatement statement =
            assignment("RESULT = %SUBST(NAME:1:3);");

        BuiltInFunctionExpression function =
            assertInstanceOf(
                BuiltInFunctionExpression.class,
                statement.getValue()
            );

        assertEquals("%SUBST", function.getFunctionName());
        assertEquals(3, function.getArguments().size());
    }

    @Test
    void shouldParseNestedBuiltInFunctions() {
        AssignmentStatement statement =
            assignment("RESULT = %TRIM(%UPPER(NAME));");

        BuiltInFunctionExpression outer =
            assertInstanceOf(
                BuiltInFunctionExpression.class,
                statement.getValue()
            );

        assertEquals("%TRIM", outer.getFunctionName());

        BuiltInFunctionExpression inner =
            assertInstanceOf(
                BuiltInFunctionExpression.class,
                outer.getArguments().get(0)
            );

        assertEquals("%UPPER", inner.getFunctionName());
    }

    @Test
    void shouldParseBuiltInFunctionInsideArithmeticExpression() {
        AssignmentStatement statement =
            assignment("RESULT = %LEN(NAME) + 10;");

        BinaryExpression expression =
            assertInstanceOf(
                BinaryExpression.class,
                statement.getValue()
            );
    }
}