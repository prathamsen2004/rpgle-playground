package com.rpgle.ast.expression;

import java.util.List;
import java.util.Objects;

public class BuiltInFunctionExpression implements Expression {

    private final String functionName;
    private final List<Expression> arguments;

    public BuiltInFunctionExpression(
            String functionName,
            List<Expression> arguments) {

        this.functionName = Objects.requireNonNull(
            functionName,
            "Function name cannot be null."
        );

        if (functionName.isBlank()) {
            throw new IllegalArgumentException(
                "Function name cannot be blank."
            );
        }

        this.arguments = List.copyOf(
            Objects.requireNonNull(
                arguments,
                "Arguments cannot be null."
            )
        );
    }

    public String getFunctionName() {
        return functionName;
    }

    public List<Expression> getArguments() {
        return arguments;
    }
}