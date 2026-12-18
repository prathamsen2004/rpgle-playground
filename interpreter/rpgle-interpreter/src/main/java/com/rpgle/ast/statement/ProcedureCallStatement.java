package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;

import java.util.List;
import java.util.Objects;

public class ProcedureCallStatement implements Statement {

    private final String procedureName;
    private final List<Expression> arguments;

    public ProcedureCallStatement(String procedureName) {
        this(procedureName, List.of());
    }

    public ProcedureCallStatement(
            String procedureName,
            List<Expression> arguments) {

        Objects.requireNonNull(
            procedureName,
            "Procedure name cannot be null."
        );

        if (procedureName.isBlank()) {
            throw new IllegalArgumentException(
                "Procedure name cannot be blank."
            );
        }

        this.procedureName = procedureName;
        this.arguments = List.copyOf(
            Objects.requireNonNull(
                arguments,
                "Procedure arguments cannot be null."
            )
        );
    }

    public String getProcedureName() {
        return procedureName;
    }

    public List<Expression> getArguments() {
        return arguments;
    }
}