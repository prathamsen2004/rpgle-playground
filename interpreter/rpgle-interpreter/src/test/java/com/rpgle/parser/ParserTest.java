
package com.rpgle.parser;

import com.rpgle.ast.Program;
import com.rpgle.ast.expression.BinaryExpression;
import com.rpgle.ast.expression.LiteralExpression;
import com.rpgle.ast.expression.UnaryExpression;
import com.rpgle.ast.statement.AssignmentStatement;
import com.rpgle.ast.statement.VariableDeclarationStatement;
import com.rpgle.errors.ParseException;
import com.rpgle.lexer.Lexer;
import com.rpgle.token.Token;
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

    @Test
    void shouldParseVariableDeclaration() {
        Program program = parse("DCL-S AGE INT;");

        assertEquals(1, program.getStatements().size());

        VariableDeclarationStatement declaration =
            assertInstanceOf(
                VariableDeclarationStatement.class,
                program.getStatements().get(0)
            );

        assertEquals("AGE", declaration.getName().getLexeme());
        assertEquals("INT", declaration.getDataType().getLexeme());
        assertTrue(declaration.getInitializer().isEmpty());
    }

    @Test
    void shouldParseIntegerAssignment() {
        AssignmentStatement assignment = assignment("AGE = 25;");

        assertEquals("AGE", assignment.getTarget().getName());
    }

    @Test
    void shouldParseDecimalAssignment() {
        Program program = parse("SALARY = 25000.50;");

        assertEquals(1, program.getStatements().size());
    }

    @Test
    void shouldParseStringAssignment() {
        Program program = parse("NAME = 'Pratham';");

        assertEquals(1, program.getStatements().size());
    }

    @Test
    void shouldParseVariableAssignment() {
        Program program = parse("AGE = OTHER_AGE;");

        assertEquals(1, program.getStatements().size());
    }

    @Test
    void shouldRejectMissingSemicolon() {
        ParseException exception = assertThrows(
            ParseException.class,
            () -> parse("AGE = 25")
        );

        assertTrue(exception.getMessage().contains("Expected ';'"));
        assertEquals(1, exception.getLine());
    }

    @Test
    void shouldRespectMultiplicationPrecedence() {
        AssignmentStatement assignment = assignment("RESULT = 10 + 5 * 2;");

        BinaryExpression addition = assertInstanceOf(
            BinaryExpression.class,
            assignment.getValue()
        );

        assertEquals("+", addition.getOperator().getLexeme());

        BinaryExpression multiplication = assertInstanceOf(
            BinaryExpression.class,
            addition.getRight()
        );

        assertEquals("*", multiplication.getOperator().getLexeme());
    }

    @Test
    void shouldRespectParentheses() {
        AssignmentStatement assignment =
            assignment("RESULT = (10 + 5) * 2;");

        BinaryExpression multiplication = assertInstanceOf(
            BinaryExpression.class,
            assignment.getValue()
        );

        assertEquals("*", multiplication.getOperator().getLexeme());

        BinaryExpression addition = assertInstanceOf(
            BinaryExpression.class,
            multiplication.getLeft()
        );

        assertEquals("+", addition.getOperator().getLexeme());
    }

    @Test
    void shouldParseDivisionAndSubtraction() {
        AssignmentStatement assignment =
            assignment("RESULT = 20 / 5 - 2;");

        BinaryExpression subtraction = assertInstanceOf(
            BinaryExpression.class,
            assignment.getValue()
        );

        assertEquals("-", subtraction.getOperator().getLexeme());

        BinaryExpression division = assertInstanceOf(
            BinaryExpression.class,
            subtraction.getLeft()
        );

        assertEquals("/", division.getOperator().getLexeme());
    }

    @Test
    void shouldParseUnaryMinus() {
        AssignmentStatement assignment = assignment("RESULT = -10;");

        UnaryExpression unary = assertInstanceOf(
            UnaryExpression.class,
            assignment.getValue()
        );

        assertEquals("-", unary.getOperator().getLexeme());

        LiteralExpression literal = assertInstanceOf(
            LiteralExpression.class,
            unary.getRight()
        );

        assertEquals(10, literal.getValue());
    }
}
