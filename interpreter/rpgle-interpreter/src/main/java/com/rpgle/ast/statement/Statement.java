package com.rpgle.ast.statement;

import com.rpgle.token.Token;

/**
 * Base interface for all executable RPGLE statements.
 */
public interface Statement {

    /**
     * Returns the source token associated with this statement,
     * or null when source information is unavailable.
     */
    default Token getSourceToken() {
        return null;
    }
}