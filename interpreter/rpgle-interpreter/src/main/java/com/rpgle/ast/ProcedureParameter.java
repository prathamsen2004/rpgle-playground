package com.rpgle.ast;

import com.rpgle.ast.statement.DataTypeDescriptor;
import com.rpgle.token.Token;

import java.util.Objects;

public class ProcedureParameter {

    private final Token name;
    private final DataTypeDescriptor dataType;

    public ProcedureParameter(
            Token name,
            DataTypeDescriptor dataType) {

        this.name = Objects.requireNonNull(
            name,
            "Parameter name cannot be null."
        );

        this.dataType = Objects.requireNonNull(
            dataType,
            "Parameter data type cannot be null."
        );
    }

    public Token getName() {
        return name;
    }

    public DataTypeDescriptor getDataType() {
        return dataType;
    }
}