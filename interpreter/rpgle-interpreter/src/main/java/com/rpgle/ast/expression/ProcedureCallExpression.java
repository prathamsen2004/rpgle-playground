package com.rpgle.ast.expression;

import java.util.List;
import java.util.Objects;

public class ProcedureCallExpression implements Expression {

    private final String procedureName;
    private final List<Expression> arguments;

    public ProcedureCallExpression(
            String procedureName,
            List<Expression> arguments) {

        this.procedureName = Objects.requireNonNull(
            procedureName,
            "Procedure name cannot be null."
        );

        if (procedureName.isBlank()) {
            throw new IllegalArgumentException("Procedure name cannot be blank.");
        }

        this.arguments = List.copyOf(
            Objects.requireNonNull(arguments, "Procedure arguments cannot be null.")
        );
    }

    public String getProcedureName() {
        return procedureName;
    }

    public List<Expression> getArguments() {
        return arguments;
    }
}