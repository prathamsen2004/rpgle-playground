
package com.rpgle.runtime;

import com.rpgle.ast.Program;
import com.rpgle.ast.expression.*;
import com.rpgle.ast.statement.*;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Executes the supported RPGLE AST.
 *
 * Each execution receives an independent runtime environment.
 * An injected environment is used for the first execution only.
 */
public class Interpreter {

    private static final int DEFAULT_MAX_LOOP_ITERATIONS = 100_000;

    private final Environment initialEnvironment;
    private final int maxLoopIterations;

    private Environment environment;
    private final List<String> output = new ArrayList<>();

    private int loopIterations;
    private boolean hasExecuted;

    public Interpreter() {
        this(new Environment(), DEFAULT_MAX_LOOP_ITERATIONS);
    }

    public Interpreter(Environment environment) {
        this(environment, DEFAULT_MAX_LOOP_ITERATIONS);
    }

    public Interpreter(Environment environment, int maxLoopIterations) {
        this.initialEnvironment = Objects.requireNonNull(environment);

        if (maxLoopIterations <= 0) {
            throw new IllegalArgumentException(
                "Maximum loop iterations must be positive."
            );
        }

        this.maxLoopIterations = maxLoopIterations;
        this.environment = environment;
    }

    /**
     * Executes a complete program in an independent environment.
     *
     * The injected environment is used only for the first execution.
     * Every subsequent execution starts with a fresh environment.
     */
    public List<String> execute(Program program) {
        Objects.requireNonNull(program, "Program cannot be null.");

        environment = hasExecuted
            ? new Environment()
            : initialEnvironment;

        hasExecuted = true;

        output.clear();
        loopIterations = 0;

        executeStatements(program.getStatements());

        return List.copyOf(output);
    }

    /**
     * Returns the environment used by the latest execution.
     */
    public Environment getEnvironment() {
        return environment;
    }

    private void executeStatements(List<Statement> statements) {
        for (Statement statement : statements) {
            executeStatement(statement);
        }
    }

    private void executeStatement(Statement statement) {

        if (statement instanceof VariableDeclarationStatement declaration) {
            executeDeclaration(declaration);

        } else if (statement instanceof AssignmentStatement assignment) {
            executeAssignment(assignment);

        } else if (statement instanceof DisplayStatement display) {
            Object value = evaluate(display.getExpression());
            output.add(formatValue(value));

        } else if (statement instanceof IfStatement ifStatement) {
            executeIf(ifStatement);

        } else if (statement instanceof DoWhileStatement doWhile) {
            executeDoWhile(doWhile);

        } else {
            throw new RuntimeException(
                "Unsupported statement: "
                    + statement.getClass().getSimpleName()
            );
        }
    }

    private void executeDeclaration(
            VariableDeclarationStatement declaration) {

        String name = declaration.getName().getLexeme();
        TokenType type = declaration.getDataType().getType();

        Object initialValue = declaration.getInitializer()
            .map(this::evaluate)
            .orElse(null);

        environment.declare(name, type, initialValue);
    }

    private void executeAssignment(AssignmentStatement assignment) {

        String name = assignment.getTarget().getName();
        Object value = evaluate(assignment.getValue());

        environment.assign(name, value);
    }

    private void executeIf(IfStatement statement) {

        boolean condition = requireBoolean(
            evaluate(statement.getCondition()),
            "IF condition"
        );

        if (condition) {
            executeStatements(statement.getThenBranch());
        } else {
            executeStatements(statement.getElseBranch());
        }
    }

    private void executeDoWhile(DoWhileStatement statement) {

        while (requireBoolean(
                evaluate(statement.getCondition()),
                "DOW condition")) {

            if (++loopIterations > maxLoopIterations) {
                throw new RuntimeException(
                    "Maximum loop iteration limit exceeded: "
                        + maxLoopIterations
                );
            }

            executeStatements(statement.getBody());
        }
    }

    private Object evaluate(Expression expression) {

        try {
            if (expression instanceof LiteralExpression literal) {
                return literal.getValue();
            }

            if (expression instanceof VariableExpression variable) {
                return environment.get(variable.getName());
            }

            if (expression instanceof UnaryExpression unary) {
                return evaluateUnary(unary);
            }

            if (expression instanceof BinaryExpression binary) {
                return evaluateBinary(binary);
            }

            throw new RuntimeException(
                "Unsupported expression: "
                    + expression.getClass().getSimpleName()
            );

        } catch (IllegalStateException | IllegalArgumentException exception) {
            throw new RuntimeException(
                exception.getMessage(),
                exception
            );
        }
    }

    private Object evaluateUnary(UnaryExpression expression) {

        Object value = evaluate(expression.getRight());
        TokenType operator = expression.getOperator().getType();

        double number = requireNumber(value, "Unary expression");

        return switch (operator) {
            case PLUS -> number;
            case MINUS -> -number;
            default -> throw new RuntimeException(
                "Unsupported unary operator: " + operator
            );
        };
    }

    private Object evaluateBinary(BinaryExpression expression) {

        Object left = evaluate(expression.getLeft());
        Object right = evaluate(expression.getRight());

        Token operator = expression.getOperator();

        return switch (operator.getType()) {

            case PLUS -> add(left, right);

            case MINUS ->
                requireNumber(left, "Subtraction")
                    - requireNumber(right, "Subtraction");

            case MULTIPLY ->
                requireNumber(left, "Multiplication")
                    * requireNumber(right, "Multiplication");

            case DIVIDE -> divide(left, right);

            case GREATER_THAN ->
                compare(left, right) > 0;

            case LESS_THAN ->
                compare(left, right) < 0;

            case GREATER_THAN_OR_EQUAL ->
                compare(left, right) >= 0;

            case LESS_THAN_OR_EQUAL ->
                compare(left, right) <= 0;

            case NOT_EQUAL ->
                !valuesEqual(left, right);

            case ASSIGN, EQUAL ->
                valuesEqual(left, right);

            default -> throw new RuntimeException(
                "Unsupported binary operator: " + operator.getLexeme()
            );
        };
    }

    private Object add(Object left, Object right) {

        if (left instanceof String && right instanceof String) {
            return (String) left + right;
        }

        return requireNumber(left, "Addition")
            + requireNumber(right, "Addition");
    }

    private Object divide(Object left, Object right) {

        double divisor = requireNumber(right, "Division");

        if (divisor == 0.0) {
            throw new RuntimeException("Division by zero.");
        }

        return requireNumber(left, "Division") / divisor;
    }

    private double requireNumber(Object value, String operation) {

        if (value instanceof Number number) {
            double result = number.doubleValue();

            if (Double.isFinite(result)) {
                return result;
            }
        }

        throw new RuntimeException(
            operation + " requires numeric values."
        );
    }

    private int compare(Object left, Object right) {

        if (left instanceof Number && right instanceof Number) {
            return Double.compare(
                ((Number) left).doubleValue(),
                ((Number) right).doubleValue()
            );
        }

        if (left instanceof String && right instanceof String) {
            return ((String) left).compareTo((String) right);
        }

        throw new RuntimeException(
            "Cannot compare values of different or unsupported types."
        );
    }

    private boolean valuesEqual(Object left, Object right) {

        if (left instanceof Number && right instanceof Number) {
            return Double.compare(
                ((Number) left).doubleValue(),
                ((Number) right).doubleValue()
            ) == 0;
        }

        return Objects.equals(left, right);
    }

    private boolean requireBoolean(Object value, String context) {

        if (value instanceof Boolean result) {
            return result;
        }

        throw new RuntimeException(
            context + " must evaluate to a boolean value."
        );
    }

    private String formatValue(Object value) {

        if (value instanceof Double number
                && number == Math.rint(number)
                && number >= Long.MIN_VALUE
                && number <= Long.MAX_VALUE) {
            return Long.toString(number.longValue());
        }

        return String.valueOf(value);
    }
}
