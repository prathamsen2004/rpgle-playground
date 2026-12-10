
package com.rpgle.ast.statement;

import com.rpgle.ast.expression.Expression;
import com.rpgle.token.Token;

import java.util.Objects;
import java.util.Optional;

/**
 * Represents a variable declaration in an RPGLE program.
 *
 * Example: DCL-S AGE INT;
 */
public class VariableDeclarationStatement implements Statement {

    private final Token name;
    private final Token dataType;
    private final Optional<Expression> initializer;

    public VariableDeclarationStatement(
            Token name,
            Token dataType,
            Optional<Expression> initializer) {

        this.name = Objects.requireNonNull(
            name, "Variable name token cannot be null."
        );

        this.dataType = Objects.requireNonNull(
            dataType, "Data type token cannot be null."
        );

        this.initializer = Objects.requireNonNull(
            initializer, "Initializer cannot be null."
        );
    }

    public Token getName() {
        return name;
    }

    public Token getDataType() {
        return dataType;
    }

    public Optional<Expression> getInitializer() {
        return initializer;
    }
}
