package com.rpgle.ast;

import com.rpgle.ast.statement.Statement;

import java.util.List;
import java.util.Objects;

/**
 * Represents a complete RPGLE program.
 */
public class Program {

    private final List<Statement> statements;
    private final List<ProcedureDeclaration> procedures;

    public Program(List<Statement> statements) {
        this(statements, List.of());
    }

    public Program(
            List<Statement> statements,
            List<ProcedureDeclaration> procedures) {

        this.statements = List.copyOf(
            Objects.requireNonNull(
                statements,
                "Program statements cannot be null."
            )
        );

        this.procedures = List.copyOf(
            Objects.requireNonNull(
                procedures,
                "Program procedures cannot be null."
            )
        );
    }

    public List<Statement> getStatements() {
        return statements;
    }

    public List<ProcedureDeclaration> getProcedures() {
        return procedures;
    }
}