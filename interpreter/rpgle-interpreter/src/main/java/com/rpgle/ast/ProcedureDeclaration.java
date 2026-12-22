package com.rpgle.ast;

import com.rpgle.ast.statement.DataTypeDescriptor;
import com.rpgle.ast.statement.Statement;

import java.util.List;
import java.util.Objects;

public class ProcedureDeclaration {

    private final String name;
    private final List<ProcedureParameter> parameters;
    private final DataTypeDescriptor returnType;
    private final List<Statement> body;

    public ProcedureDeclaration(String name, List<Statement> body) {
        this(name, List.of(), null, body);
    }

    public ProcedureDeclaration(
            String name,
            List<ProcedureParameter> parameters,
            List<Statement> body) {
        this(name, parameters, null, body);
    }

    public ProcedureDeclaration(
            String name,
            List<ProcedureParameter> parameters,
            DataTypeDescriptor returnType,
            List<Statement> body) {

        this.name = Objects.requireNonNull(name, "Procedure name cannot be null.");

        if (name.isBlank()) {
            throw new IllegalArgumentException("Procedure name cannot be blank.");
        }

        this.parameters = List.copyOf(
            Objects.requireNonNull(parameters, "Procedure parameters cannot be null.")
        );

        this.returnType = returnType;

        this.body = List.copyOf(
            Objects.requireNonNull(body, "Procedure body cannot be null.")
        );
    }

    public String getName() {
        return name;
    }

    public List<ProcedureParameter> getParameters() {
        return parameters;
    }

    public DataTypeDescriptor getReturnType() {
        return returnType;
    }

    public List<Statement> getBody() {
        return body;
    }
}