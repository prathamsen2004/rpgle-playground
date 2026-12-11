
package com.rpgle.runtime;

/**
 * Represents an error encountered during RPGLE program execution.
 */
public class RuntimeException extends java.lang.RuntimeException {

    public RuntimeException(String message) {
        super(message);
    }

    public RuntimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
