
package com.rpgle.ast;

import com.rpgle.ast.statement.Statement;

import java.util.List;
import java.util.Objects;

/**
 * Represents a complete RPGLE program.
 */
public class Program {

    private final List<Statement> statements;

    public Program(List<Statement> statements) {
        this.statements = List.copyOf(
            Objects.requireNonNull(
                statements,
                "Program statements cannot be null."
            )
        );
    }

    public List<Statement> getStatements() {
        return statements;
    }
}
