package com.rpgle.runtime;

import com.rpgle.ast.Program;
import com.rpgle.ast.ProcedureDeclaration;
import com.rpgle.ast.ProcedureParameter;
import com.rpgle.ast.expression.*;
import com.rpgle.ast.statement.*;
import com.rpgle.token.Token;
import com.rpgle.token.TokenType;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class Interpreter {

    private static final int DEFAULT_MAX_LOOP_ITERATIONS = 100_000;
    private static final MathContext DIVISION_CONTEXT = MathContext.DECIMAL128;

    private final Environment initialEnvironment;
    private final int maxLoopIterations;

    private Environment environment;
    private final List<String> output = new ArrayList<>();
    private final Map<String, ProcedureDeclaration> procedures =
        new LinkedHashMap<>();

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

    public List<String> execute(Program program) {
        Objects.requireNonNull(program, "Program cannot be null.");

        environment = hasExecuted
            ? new Environment()
            : initialEnvironment;

        hasExecuted = true;
        output.clear();
        loopIterations = 0;

        registerProcedures(program);
        executeStatements(program.getStatements());

        return List.copyOf(output);
    }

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
            output.add(formatValue(evaluate(display.getExpression())));

        } else if (statement instanceof IfStatement ifStatement) {
            executeIf(ifStatement);

        } else if (statement instanceof DoWhileStatement doWhile) {
            executeDoWhile(doWhile);

        } else if (statement instanceof ProcedureCallStatement call) {
            executeProcedureCall(call);

        } else {
            throw new RuntimeException(
                "Unsupported statement: "
                    + statement.getClass().getSimpleName()
            );
        }
    }

    private void registerProcedures(Program program) {
        procedures.clear();

        for (ProcedureDeclaration procedure : program.getProcedures()) {
            String key = procedure.getName().toUpperCase(Locale.ROOT);

            if (procedures.putIfAbsent(key, procedure) != null) {
                throw new RuntimeException(
                    "Procedure '" + procedure.getName()
                        + "' is already declared."
                );
            }
        }
    }

    private void executeProcedureCall(ProcedureCallStatement call) {
        String name = call.getProcedureName();
        String key = name.toUpperCase(Locale.ROOT);

        ProcedureDeclaration procedure = procedures.get(key);

        if (procedure == null) {
            throw new RuntimeException(
                "Procedure '" + name + "' is not declared."
            );
        }

        List<ProcedureParameter> parameters = procedure.getParameters();
        List<Expression> arguments = call.getArguments();

        if (arguments.size() != parameters.size()) {
            throw new RuntimeException(
                "Procedure '" + name + "' expects "
                    + parameters.size() + " argument(s), but received "
                    + arguments.size() + "."
            );
        }

        // Evaluate arguments in the caller's environment.
        List<Object> argumentValues = new ArrayList<>();

        for (Expression argument : arguments) {
            argumentValues.add(evaluate(argument));
        }

        Environment previousEnvironment = environment;
        environment = new Environment(previousEnvironment);

        try {
            // Bind evaluated values to procedure parameters.
            for (int i = 0; i < parameters.size(); i++) {
                ProcedureParameter parameter = parameters.get(i);

                environment.declare(
                    parameter.getName().getLexeme(),
                    parameter.getDataType(),
                    argumentValues.get(i)
                );
            }

            executeStatements(procedure.getBody());
        } finally {
            environment = previousEnvironment;
        }
    }

    private void executeDeclaration(
            VariableDeclarationStatement declaration) {

        String name = declaration.getName().getLexeme();
        TokenType type = declaration.getDataType().getType();

        Object initialValue = declaration.getInitializer()
            .map(this::evaluate)
            .orElse(null);

        environment.declare(
            name,
            declaration.getDataTypeDescriptor(),
            initialValue
        );
    }

    private void executeAssignment(AssignmentStatement assignment) {
        String name = assignment.getTarget().getName();
        Object value = evaluate(assignment.getValue());

        try {
            environment.assign(name, value);
        } catch (IllegalStateException | IllegalArgumentException exception) {
            throw new RuntimeException(
                exception.getMessage(),
                exception
            );
        }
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

        if (operator == TokenType.NOT) {
            return !requireBoolean(value, "NOT operand");
        }

        BigDecimal number = requireNumber(value, "Unary expression");

        return switch (operator) {
            case PLUS -> number;
            case MINUS -> number.negate();
            default -> throw new RuntimeException(
                "Unsupported unary operator: " + operator
            );
        };
    }

    private Object evaluateBinary(BinaryExpression expression) {
        Token operator = expression.getOperator();
        TokenType operatorType = operator.getType();

        Object left = evaluate(expression.getLeft());

        // Short-circuit AND: skip right operand when left is false.
        if (operatorType == TokenType.AND) {
            boolean leftBoolean = requireBoolean(left, "AND left operand");

            if (!leftBoolean) {
                return false;
            }

            return requireBoolean(
                evaluate(expression.getRight()),
                "AND right operand"
            );
        }

        // Short-circuit OR: skip right operand when left is true.
        if (operatorType == TokenType.OR) {
            boolean leftBoolean = requireBoolean(left, "OR left operand");

            if (leftBoolean) {
                return true;
            }

            return requireBoolean(
                evaluate(expression.getRight()),
                "OR right operand"
            );
        }

        Object right = evaluate(expression.getRight());

        return switch (operatorType) {
            case PLUS -> add(left, right);

            case MINUS ->
                requireNumber(left, "Subtraction")
                    .subtract(requireNumber(right, "Subtraction"));

            case MULTIPLY ->
                requireNumber(left, "Multiplication")
                    .multiply(requireNumber(right, "Multiplication"));

            case DIVIDE -> divide(left, right);

            case GREATER_THAN -> compare(left, right) > 0;
            case LESS_THAN -> compare(left, right) < 0;
            case GREATER_THAN_OR_EQUAL -> compare(left, right) >= 0;
            case LESS_THAN_OR_EQUAL -> compare(left, right) <= 0;
            case NOT_EQUAL -> !valuesEqual(left, right);
            case ASSIGN, EQUAL -> valuesEqual(left, right);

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
            .add(requireNumber(right, "Addition"));
    }

    private Object divide(Object left, Object right) {
        BigDecimal divisor = requireNumber(right, "Division");

        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
            throw new RuntimeException("Division by zero.");
        }

        return requireNumber(left, "Division")
            .divide(divisor, DIVISION_CONTEXT);
    }

    private BigDecimal requireNumber(Object value, String operation) {
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }

        if (value instanceof Number number) {
            try {
                return new BigDecimal(number.toString());
            } catch (NumberFormatException exception) {
                throw new RuntimeException(
                    operation + " requires valid numeric values.",
                    exception
                );
            }
        }

        throw new RuntimeException(
            operation + " requires numeric values."
        );
    }

    private int compare(Object left, Object right) {
        if (left instanceof Number && right instanceof Number) {
            return requireNumber(left, "Comparison")
                .compareTo(requireNumber(right, "Comparison"));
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
            return requireNumber(left, "Equality")
                .compareTo(requireNumber(right, "Equality")) == 0;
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
        if (value instanceof BigDecimal decimal) {
            return decimal.stripTrailingZeros().toPlainString();
        }

        if (value instanceof Double number
                && number == Math.rint(number)
                && number >= Long.MIN_VALUE
                && number <= Long.MAX_VALUE) {
            return Long.toString(number.longValue());
        }

        return String.valueOf(value);
    }
}