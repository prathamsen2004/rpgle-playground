package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;
import com.rpgle.token.Token;

import java.util.List;
import java.util.Objects;

public class ProcedureCallStatement implements Statement {

    private final String procedureName;
    private final List<Expression> arguments;
    private final Token sourceToken;

    public ProcedureCallStatement(String procedureName) {
        this(procedureName, List.of(), null);
    }

    public ProcedureCallStatement(
            String procedureName,
            List<Expression> arguments) {
        this(procedureName, arguments, null);
    }

    public ProcedureCallStatement(
            String procedureName,
            List<Expression> arguments,
            Token sourceToken) {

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
        this.sourceToken = sourceToken;
    }

    public String getProcedureName() {
        return procedureName;
    }

    public List<Expression> getArguments() {
        return arguments;
    }

    @Override
    public Token getSourceToken() {
        return sourceToken;
    }
}