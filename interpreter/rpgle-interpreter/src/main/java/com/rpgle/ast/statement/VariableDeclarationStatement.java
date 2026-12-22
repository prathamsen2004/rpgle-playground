
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;
import com.rpgle.token.Token;

import java.util.Objects;
import java.util.Optional;

public class VariableDeclarationStatement implements Statement {

    private final Token name;
    private final Token dataType;
    private final DataTypeDescriptor dataTypeDescriptor;
    private final Optional<Expression> initializer;

    // Backward-compatible constructor.
    public VariableDeclarationStatement(
            Token name,
            Token dataType,
            Optional<Expression> initializer) {

        this(
            name,
            dataType,
            new DataTypeDescriptor(
                dataType.getType(),
                null,
                null,
                null
            ),
            initializer
        );
    }

    // Constructor with complete data type information.
    public VariableDeclarationStatement(
            Token name,
            Token dataType,
            DataTypeDescriptor dataTypeDescriptor,
            Optional<Expression> initializer) {

        this.name = Objects.requireNonNull(name);
        this.dataType = Objects.requireNonNull(dataType);
        this.dataTypeDescriptor =
            Objects.requireNonNull(dataTypeDescriptor);
        this.initializer = Objects.requireNonNull(initializer);
    }

    @Override
    public Token getSourceToken() {
        return name;
    }

    public Token getName() {
        return name;
    }

    public Token getDataType() {
        return dataType;
    }

    public DataTypeDescriptor getDataTypeDescriptor() {
        return dataTypeDescriptor;
    }

    public Optional<Expression> getInitializer() {
        return initializer;
    }
}
