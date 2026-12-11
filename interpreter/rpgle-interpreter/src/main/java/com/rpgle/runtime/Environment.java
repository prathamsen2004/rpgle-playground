
package com.rpgle.runtime;

import com.rpgle.token.TokenType;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Stores variables and their values during RPGLE program execution.
 */
public class Environment {

    private final Map<String, Variable> variables = new LinkedHashMap<>();

    /**
     * Represents a declared runtime variable.
     */
    private static class Variable {
        private final TokenType type;
        private Object value;

        private Variable(TokenType type, Object value) {
            this.type = type;
            this.value = value;
        }
    }

    /**
     * Declares a new variable.
     */
    public void declare(String name, TokenType type, Object initialValue) {
        String key = normalize(name);

        if (variables.containsKey(key)) {
            throw new IllegalStateException(
                "Variable '" + name + "' is already declared."
            );
        }

        Object value = initialValue != null
            ? validateValue(name, type, initialValue)
            : defaultValue(type);

        variables.put(key, new Variable(type, value));
    }

    /**
     * Returns the value of a declared variable.
     */
    public Object get(String name) {
        Variable variable = variables.get(normalize(name));

        if (variable == null) {
            throw new IllegalStateException(
                "Variable '" + name + "' is not declared."
            );
        }

        return variable.value;
    }

    /**
     * Updates the value of an existing variable.
     */
    public void assign(String name, Object value) {
        String key = normalize(name);
        Variable variable = variables.get(key);

        if (variable == null) {
            throw new IllegalStateException(
                "Variable '" + name + "' is not declared."
            );
        }

        variable.value = validateValue(
            name,
            variable.type,
            value
        );
    }

    /**
     * Checks whether a variable exists.
     */
    public boolean isDeclared(String name) {
        return variables.containsKey(normalize(name));
    }

    private Object defaultValue(TokenType type) {
        return switch (type) {
            case INT -> 0;
            case CHAR, VARCHAR -> "";
            default -> throw new IllegalArgumentException(
                "Unsupported variable type: " + type
            );
        };
    }

    private Object validateValue(
            String name,
            TokenType type,
            Object value) {

        if (value == null) {
            throw new IllegalArgumentException(
                "Variable '" + name + "' cannot contain null."
            );
        }

        return switch (type) {
            case INT -> validateInteger(name, value);
            case CHAR, VARCHAR -> validateString(name, value);
            default -> throw new IllegalArgumentException(
                "Unsupported variable type: " + type
            );
        };
    }

    private Object validateInteger(String name, Object value) {
        if (value instanceof Integer) {
            return value;
        }

        if (value instanceof Number number) {
            double numericValue = number.doubleValue();

            if (Double.isFinite(numericValue)
                    && numericValue == Math.rint(numericValue)
                    && numericValue >= Integer.MIN_VALUE
                    && numericValue <= Integer.MAX_VALUE) {
                return (int) numericValue;
            }
        }

        throw new IllegalArgumentException(
            "Variable '" + name + "' requires an integer value."
        );
    }

    private Object validateString(String name, Object value) {
        if (value instanceof String) {
            return value;
        }

        throw new IllegalArgumentException(
            "Variable '" + name + "' requires a string value."
        );
    }

    private String normalize(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Variable name cannot be null or blank."
            );
        }

        return name.toUpperCase(Locale.ROOT);
    }
}
