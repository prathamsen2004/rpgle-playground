package com.rpgle.ast;

import com.rpgle.ast.statement.Statement;

import java.util.List;
import java.util.Objects;

/**
 * Represents a procedure declaration in an RPGLE program.
 */
public class ProcedureDeclaration {

    private final String name;
    private final List<ProcedureParameter> parameters;
    private final List<Statement> body;

    // Backward-compatible constructor
    public ProcedureDeclaration(String name, List<Statement> body) {
        this(name, List.of(), body);
    }

    public ProcedureDeclaration(
            String name,
            List<ProcedureParameter> parameters,
            List<Statement> body) {

        this.name = Objects.requireNonNull(
            name,
            "Procedure name cannot be null."
        );

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                "Procedure name cannot be blank."
            );
        }

        this.parameters = List.copyOf(
            Objects.requireNonNull(
                parameters,
                "Procedure parameters cannot be null."
            )
        );

        this.body = List.copyOf(
            Objects.requireNonNull(
                body,
                "Procedure body cannot be null."
            )
        );
    }

    public String getName() {
        return name;
    }

    public List<ProcedureParameter> getParameters() {
        return parameters;
    }

    public List<Statement> getBody() {
        return body;
    }
}