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
    private static final int DEFAULT_MAX_PROCEDURE_CALL_DEPTH = 100;
    private static final int DEFAULT_MAX_OUTPUT_LINES = 1_000;
    private static final int DEFAULT_MAX_OUTPUT_CHARACTERS = 100_000;
    private static final long DEFAULT_MAX_EXECUTION_TIME_MILLIS = 2_000;
    private static final MathContext DIVISION_CONTEXT = MathContext.DECIMAL128;

    private final Environment initialEnvironment;
    private final int maxLoopIterations;
    private final int maxProcedureCallDepth;
    private final int maxOutputLines;
    private final int maxOutputCharacters;
    private final long maxExecutionTimeNanos;
    private long executionStartNanos;
    private int outputCharacters;

    private Environment environment;
    private final List<String> output = new ArrayList<>();
    private final Map<String, ProcedureDeclaration> procedures =
        new LinkedHashMap<>();

    private int loopIterations;
    private int procedureCallDepth;
    private boolean hasExecuted;

    public Interpreter() {
        this(new Environment(), DEFAULT_MAX_LOOP_ITERATIONS, DEFAULT_MAX_PROCEDURE_CALL_DEPTH, DEFAULT_MAX_OUTPUT_LINES, DEFAULT_MAX_OUTPUT_CHARACTERS);
    }

    public Interpreter(Environment environment) {
        this(environment, DEFAULT_MAX_LOOP_ITERATIONS, DEFAULT_MAX_PROCEDURE_CALL_DEPTH, DEFAULT_MAX_OUTPUT_LINES, DEFAULT_MAX_OUTPUT_CHARACTERS);
    }

    public Interpreter(Environment environment, int maxLoopIterations) {
        this(environment, maxLoopIterations, DEFAULT_MAX_PROCEDURE_CALL_DEPTH, DEFAULT_MAX_OUTPUT_LINES, DEFAULT_MAX_OUTPUT_CHARACTERS);
    }

    public Interpreter(Environment environment, int maxLoopIterations, int maxProcedureCallDepth) {
        this(environment, maxLoopIterations, maxProcedureCallDepth, DEFAULT_MAX_OUTPUT_LINES, DEFAULT_MAX_OUTPUT_CHARACTERS, DEFAULT_MAX_EXECUTION_TIME_MILLIS);
    }

    public Interpreter(Environment environment, int maxLoopIterations, int maxProcedureCallDepth, int maxOutputLines, int maxOutputCharacters) {
        this(environment, maxLoopIterations, maxProcedureCallDepth, maxOutputLines, maxOutputCharacters, DEFAULT_MAX_EXECUTION_TIME_MILLIS);
    }

    public Interpreter(Environment environment, int maxLoopIterations, int maxProcedureCallDepth, int maxOutputLines, int maxOutputCharacters, long maxExecutionTimeMillis) {
        this.initialEnvironment = Objects.requireNonNull(environment);

        if (maxLoopIterations <= 0) {
            throw new IllegalArgumentException("Maximum loop iterations must be positive.");
        }

        if (maxProcedureCallDepth <= 0) {
            throw new IllegalArgumentException("Maximum procedure call depth must be positive.");
        }

        this.maxLoopIterations = maxLoopIterations;
        this.maxProcedureCallDepth = maxProcedureCallDepth;
        if (maxOutputLines <= 0 || maxOutputCharacters <= 0) {
            throw new IllegalArgumentException("Output limits must be positive.");
        }
        this.maxOutputLines = maxOutputLines;
        this.maxOutputCharacters = maxOutputCharacters;
        if (maxExecutionTimeMillis <= 0) {
            throw new IllegalArgumentException("Maximum execution time must be positive.");
        }
        this.maxExecutionTimeNanos = java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(maxExecutionTimeMillis);
        this.environment = environment;
    }
    public List<String> execute(Program program) {
        Objects.requireNonNull(program, "Program cannot be null.");

        environment = hasExecuted
            ? new Environment()
            : initialEnvironment;

        hasExecuted = true;
        output.clear();
        outputCharacters = 0;
        loopIterations = 0;
        procedureCallDepth = 0;

        executionStartNanos = System.nanoTime();
        registerProcedures(program);
        try {
            executeStatements(program.getStatements());
        } catch (ProgramEndSignal signal) {
            // *INLR = *ON terminates the complete program.
        }

        return List.copyOf(output);
    }

    public Environment getEnvironment() {
        return environment;
    }

    private void checkExecutionTime() {
        if (System.nanoTime() - executionStartNanos > maxExecutionTimeNanos) {
            throw new RuntimeException("Execution time limit exceeded.");
        }
    }
    private void appendOutput(String value) {
        if (output.size() >= maxOutputLines) {
            throw new RuntimeException("Output line limit exceeded.");
        }

        if (value.length() > maxOutputCharacters - outputCharacters) {
            throw new RuntimeException("Output character limit exceeded.");
        }

        output.add(value);
        outputCharacters += value.length();
    }
    private void executeStatements(List<Statement> statements) {
        for (Statement statement : statements) {
            executeStatement(statement);
        }
    }

    private void executeStatement(Statement statement) {
        checkExecutionTime();
        try {
            if (statement instanceof VariableDeclarationStatement declaration) {
                executeDeclaration(declaration);

            } else if (statement instanceof AssignmentStatement assignment) {
                executeAssignment(assignment);

            } else if (statement instanceof DisplayStatement display) {
                appendOutput(formatValue(evaluate(display.getExpression())));

            } else if (statement instanceof IfStatement ifStatement) {
                executeIf(ifStatement);

            } else if (statement instanceof DoWhileStatement doWhile) {
                executeDoWhile(doWhile);

            } else if (statement instanceof ProcedureCallStatement call) {
                executeProcedureCall(call);

            } else if (statement instanceof ProgramEndStatement programEnd) {
                if (programEnd.isEnabled()) {
                    throw new ProgramEndSignal();
                }

            } else if (statement instanceof ReturnStatement returnStatement) {
                Object value = returnStatement.hasValue()
                    ? evaluate(returnStatement.getExpression())
                    : null;

                throw new ProcedureReturnSignal(
                    value,
                    returnStatement.hasValue()
                );
            } else {
                throw new RuntimeException(
                    "Unsupported statement: "
                        + statement.getClass().getSimpleName()
                );
            }

        } catch (RuntimeException exception) {
            Token sourceToken = statement.getSourceToken();

            if (exception.hasSourceLocation() || sourceToken == null) {
                throw exception;
            }

            throw new RuntimeException(
                exception.getMessage(),
                exception,
                sourceToken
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
        invokeProcedure(call.getProcedureName(), call.getArguments(), call.getSourceToken());
    }

    private Object invokeProcedure(String name, List<Expression> arguments, Token sourceToken) {

        String key = name.toUpperCase(Locale.ROOT);
        ProcedureDeclaration procedure = procedures.get(key);

        if (procedure == null) {
            throw new RuntimeException(
                "Procedure '" + name + "' is not declared."
            );
        }

        List<ProcedureParameter> parameters = procedure.getParameters();

        if (arguments.size() != parameters.size()) {
            throw new RuntimeException(
                "Procedure '" + name + "' expects "
                    + parameters.size() + " argument(s), but received "
                    + arguments.size() + "."
            );
        }

        // Evaluate arguments in caller scope.
        List<Object> argumentValues = new ArrayList<>();

        for (Expression argument : arguments) {
            argumentValues.add(evaluate(argument));
        }

        if (procedureCallDepth >= maxProcedureCallDepth) {
            throw new RuntimeException(
                "Maximum procedure call depth exceeded: "
                    + maxProcedureCallDepth
            );
        }

        procedureCallDepth++;

        Environment previousEnvironment = environment;
        environment = new Environment(previousEnvironment);

        try {
            for (int i = 0; i < parameters.size(); i++) {
                ProcedureParameter parameter = parameters.get(i);

                try {
                    environment.declare(
                        parameter.getName().getLexeme(),
                        parameter.getDataType(),
                        argumentValues.get(i)
                    );
                } catch (IllegalArgumentException exception) {
                    throw new com.rpgle.errors.TypeDiagnosticException(
                        exception.getMessage(),
                        exception,
                        sourceToken
                    );
                }
            }

            boolean returned = false;
            Object returnValue = null;
            boolean hasReturnValue = false;

            try {
                executeStatements(procedure.getBody());
            } catch (ProcedureReturnSignal signal) {
                returned = true;
                returnValue = signal.getValue();
                hasReturnValue = signal.hasValue();
            }

            DataTypeDescriptor returnType = procedure.getReturnType();

            if (returnType != null) {
                if (!returned) {
                    throw new RuntimeException(
                        "Procedure '" + name
                            + "' completed without RETURN."
                    );
                }

                if (!hasReturnValue) {
                    throw new RuntimeException(
                        "Procedure '" + name
                            + "' must return a value."
                    );
                }

                try {
                    return environment.validate(
                        name + " return value",
                        returnType,
                        returnValue
                    );
                } catch (IllegalArgumentException exception) {
                    throw new com.rpgle.errors.TypeDiagnosticException(
                        exception.getMessage(),
                        exception,
                        sourceToken
                    );
                }
            }

            if (returned && hasReturnValue) {
                throw new RuntimeException(
                    "Procedure '" + name
                        + "' does not declare a return type."
                );
            }

            return null;

        } finally {
            environment = previousEnvironment;
            procedureCallDepth--;
        }
    }
    private void executeDeclaration(
            VariableDeclarationStatement declaration) {

        String name = declaration.getName().getLexeme();

        Object initialValue = declaration.getInitializer()
            .map(this::evaluate)
            .orElse(null);

        try {
            environment.declare(
                name,
                declaration.getDataTypeDescriptor(),
                initialValue
            );
        } catch (IllegalArgumentException exception) {
            throw new com.rpgle.errors.TypeDiagnosticException(
                exception.getMessage(),
                exception,
                declaration.getSourceToken()
            );
        } catch (IllegalStateException exception) {
            throw new RuntimeException(
                exception.getMessage(),
                exception,
                declaration.getSourceToken()
            );
        }
    }

    private void executeAssignment(AssignmentStatement assignment) {
        String name = assignment.getTarget().getName();
        Object value = evaluate(assignment.getValue());

        try {
            environment.assign(name, value);
        } catch (IllegalArgumentException exception) {
            throw new com.rpgle.errors.TypeDiagnosticException(
                exception.getMessage(),
                exception,
                assignment.getSourceToken()
            );
        } catch (IllegalStateException exception) {
            throw new RuntimeException(
                exception.getMessage(),
                exception,
                assignment.getSourceToken()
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
        checkExecutionTime();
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
            if (expression instanceof BuiltInFunctionExpression function) {
                return evaluateBuiltInFunction(function);
            }
            if (expression instanceof ProcedureCallExpression call) {
                return invokeProcedure(call.getProcedureName(), call.getArguments(), null);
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

    private Object evaluateBuiltInFunction(
            BuiltInFunctionExpression function) {

        String name = function.getFunctionName().toUpperCase(Locale.ROOT);
        List<Expression> arguments = function.getArguments();
        int count = arguments.size();

        return switch (name) {
            case "%LEN", "%TRIM", "%TRIML", "%TRIMR",
                 "%UPPER", "%LOWER" -> {

                if (count != 1) {
                    throw new RuntimeException(
                        name + " expects exactly one argument."
                    );
                }

                String value = requireString(evaluate(arguments.get(0)), name);

                yield switch (name) {
                    case "%LEN" ->
                        BigDecimal.valueOf(
                            value.codePointCount(0, value.length())
                        );
                    case "%TRIM" -> trimLeft(trimRight(value));
                    case "%TRIML" -> trimLeft(value);
                    case "%TRIMR" -> trimRight(value);
                    case "%UPPER" -> value.toUpperCase(Locale.ROOT);
                    case "%LOWER" -> value.toLowerCase(Locale.ROOT);
                    default -> throw new RuntimeException(
                        "Unsupported built-in function: " + name
                    );
                };
            }

            case "%SUBST" -> evaluateSubst(arguments);
            case "%SCAN" -> evaluateScan(arguments);
            case "%REPLACE" -> evaluateReplace(arguments);
            case "%CONCAT" -> evaluateConcat(arguments);
            case "CAT" -> evaluateCat(arguments);
            case "CHECK" -> evaluateCheck(arguments, false);
            case "CHECKR" -> evaluateCheck(arguments, true);
            case "SCAN" -> evaluateStringScan(arguments);

            default -> throw new RuntimeException(
                "Unsupported built-in function: " + name
            );
        };
    }

    private Object evaluateCat(List<Expression> arguments) {

        if (arguments.size() != 2) {
            throw new RuntimeException("CAT expects exactly two arguments.");
        }

        String first = requireString(evaluate(arguments.get(0)), "CAT");
        String second = requireString(evaluate(arguments.get(1)), "CAT");

        return first + second;
    }

    private Object evaluateCheck(
            List<Expression> arguments,
            boolean reverse) {

        String name = reverse ? "CHECKR" : "CHECK";

        if (arguments.size() != 2) {
            throw new RuntimeException(
                name + " expects exactly two arguments."
            );
        }

        String comparator = requireString(
            evaluate(arguments.get(0)), name + " comparator"
        );

        String source = requireString(
            evaluate(arguments.get(1)), name + " source"
        );

        int length = source.codePointCount(0, source.length());

        for (int step = 0; step < length; step++) {
            int position = reverse ? length - step - 1 : step;
            int offset = source.offsetByCodePoints(0, position);
            int codePoint = source.codePointAt(offset);

            boolean found = comparator.codePoints()
                .anyMatch(candidate -> candidate == codePoint);

            if (!found) {
                return BigDecimal.valueOf(position + 1);
            }
        }

        return BigDecimal.ZERO;
    }

    private Object evaluateStringScan(List<Expression> arguments) {

        if (arguments.size() != 2) {
            throw new RuntimeException(
                "SCAN expects exactly two arguments."
            );
        }

        String search = requireString(
            evaluate(arguments.get(0)), "SCAN search"
        );

        String source = requireString(
            evaluate(arguments.get(1)), "SCAN source"
        );

        int index = source.indexOf(search);

        if (index < 0) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(
            source.codePointCount(0, index) + 1
        );
    }
    private Object evaluateSubst(List<Expression> arguments) {

        if (arguments.size() < 2 || arguments.size() > 3) {
            throw new RuntimeException(
                "%SUBST expects two or three arguments."
            );
        }

        String source = requireString(
            evaluate(arguments.get(0)), "%SUBST"
        );

        int sourceLength = source.codePointCount(0, source.length());
        int start = requireIndex(
            evaluate(arguments.get(1)), "%SUBST start"
        );

        int length = arguments.size() == 3
            ? requireIndex(evaluate(arguments.get(2)), "%SUBST length")
            : sourceLength - start + 1;

        if (start < 1 || start > sourceLength + 1
                || length < 0 || start - 1 + length > sourceLength) {
            throw new RuntimeException(
                "%SUBST start or length is outside the source string."
            );
        }

        int from = source.offsetByCodePoints(0, start - 1);
        int to = source.offsetByCodePoints(from, length);

        return source.substring(from, to);
    }

    private Object evaluateScan(List<Expression> arguments) {

        if (arguments.size() < 2 || arguments.size() > 4) {
            throw new RuntimeException(
                "%SCAN expects two to four arguments."
            );
        }

        String search = requireString(
            evaluate(arguments.get(0)), "%SCAN search"
        );

        String source = requireString(
            evaluate(arguments.get(1)), "%SCAN source"
        );

        int sourceLength = source.codePointCount(0, source.length());

        int start = arguments.size() >= 3
            ? requireIndex(evaluate(arguments.get(2)), "%SCAN start")
            : 1;

        int length = arguments.size() == 4
            ? requireIndex(evaluate(arguments.get(3)), "%SCAN length")
            : sourceLength - start + 1;

        if (start < 1 || start > sourceLength + 1
                || length < 0 || start - 1 + length > sourceLength) {
            throw new RuntimeException(
                "%SCAN start or length is outside the source string."
            );
        }

        int from = source.offsetByCodePoints(0, start - 1);
        int to = source.offsetByCodePoints(from, length);

        String section = source.substring(from, to);
        int found = section.indexOf(search);

        if (found < 0) {
            return BigDecimal.ZERO;
        }

        int relativePosition = section.codePointCount(0, found);

        return BigDecimal.valueOf(start + relativePosition);
    }

    private Object evaluateReplace(List<Expression> arguments) {

        if (arguments.size() < 2 || arguments.size() > 4) {
            throw new RuntimeException(
                "%REPLACE expects two to four arguments."
            );
        }

        String replacement = requireString(
            evaluate(arguments.get(0)), "%REPLACE replacement"
        );

        String source = requireString(
            evaluate(arguments.get(1)), "%REPLACE source"
        );

        int sourceLength = source.codePointCount(0, source.length());
        int replacementLength = replacement.codePointCount(
            0, replacement.length()
        );

        int start = arguments.size() >= 3
            ? requireIndex(evaluate(arguments.get(2)), "%REPLACE start")
            : 1;

        int length = arguments.size() == 4
            ? requireIndex(evaluate(arguments.get(3)), "%REPLACE length")
            : replacementLength;

        if (start < 1 || start > sourceLength + 1
                || length < 0 || length > sourceLength
                || start - 1 + length > sourceLength) {
            throw new RuntimeException(
                "%REPLACE start or length is outside the source string."
            );
        }

        int from = source.offsetByCodePoints(0, start - 1);
        int to = source.offsetByCodePoints(from, length);

        return source.substring(0, from)
            + replacement
            + source.substring(to);
    }

    private Object evaluateConcat(List<Expression> arguments) {

        if (arguments.size() < 3) {
            throw new RuntimeException(
                "%CONCAT expects a separator and at least two strings."
            );
        }

        String separator = requireString(
            evaluate(arguments.get(0)), "%CONCAT separator"
        );

        StringBuilder result = new StringBuilder();

        for (int i = 1; i < arguments.size(); i++) {

            String value = requireString(
                evaluate(arguments.get(i)), "%CONCAT"
            );

            if (i > 1) {
                result.append(separator);
            }

            result.append(value);
        }

        return result.toString();
    }

    private int requireIndex(Object value, String context) {

        BigDecimal number = requireNumber(value, context);

        try {
            return number.intValueExact();
        } catch (ArithmeticException exception) {
            throw new RuntimeException(
                context + " must be a whole number within the supported range.",
                exception
            );
        }
    }
    private String requireString(Object value, String functionName) {

        if (value instanceof String string) {
            return string;
        }

        throw new RuntimeException(
            functionName + " requires a character string argument."
        );
    }

    private String trimLeft(String value) {

        int index = 0;

        while (index < value.length() && value.charAt(index) == ' ') {
            index++;
        }

        return value.substring(index);
    }

    private String trimRight(String value) {

        int index = value.length();

        while (index > 0 && value.charAt(index - 1) == ' ') {
            index--;
        }

        return value.substring(0, index);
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

    private static final class ProgramEndSignal
            extends java.lang.RuntimeException {

        private ProgramEndSignal() {
            super(null, null, false, false);
        }
    }
    private static final class ProcedureReturnSignal
            extends java.lang.RuntimeException {

        private final Object value;
        private final boolean hasValue;

        private ProcedureReturnSignal(
                Object value,
                boolean hasValue) {
            super(null, null, false, false);
            this.value = value;
            this.hasValue = hasValue;
        }

        private Object getValue() {
            return value;
        }

        private boolean hasValue() {
            return hasValue;
        }
    }
}