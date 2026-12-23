package com.rpgle.ast.statement;

import com.rpgle.token.Token;

import java.util.Objects;

/**
 * Represents setting the *INLR indicator to *ON or *OFF.
 */
public class ProgramEndStatement implements Statement {

    private final boolean enabled;
    private final Token sourceToken;

    public ProgramEndStatement(boolean enabled, Token sourceToken) {
        this.enabled = enabled;
        this.sourceToken = Objects.requireNonNull(
            sourceToken,
            "Source token cannot be null."
        );
    }

    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public Token getSourceToken() {
        return sourceToken;
    }
}
