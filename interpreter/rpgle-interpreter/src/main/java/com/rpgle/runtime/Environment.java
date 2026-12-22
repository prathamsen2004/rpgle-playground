package com.rpgle.runtime;

import com.rpgle.ast.statement.DataTypeDescriptor;
import com.rpgle.token.TokenType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class Environment {

    private final Map<String, Variable> variables = new LinkedHashMap<>();
    private final Environment parent;

    public Environment() {
        this.parent = null;
    }

    public Environment(Environment parent) {
        this.parent = parent;
    }

    private static class Variable {
        private final DataTypeDescriptor descriptor;
        private Object value;

        private Variable(DataTypeDescriptor descriptor, Object value) {
            this.descriptor = descriptor;
            this.value = value;
        }
    }

    // Backward-compatible declaration API.
    public void declare(String name, TokenType type, Object initialValue) {
        declare(name, new DataTypeDescriptor(type, null, null, null), initialValue);
    }

    public void declare(
            String name,
            DataTypeDescriptor descriptor,
            Object initialValue) {

        String key = normalize(name);

        if (variables.containsKey(key)) {
            throw new IllegalStateException(
                "Variable '" + name + "' is already declared."
            );
        }

        Object value = initialValue != null
            ? validateValue(name, descriptor, initialValue)
            : defaultValue(descriptor);

        variables.put(key, new Variable(descriptor, value));
    }

    public Object get(String name) {
        String key = normalize(name);
        Variable variable = variables.get(key);

        if (variable != null) {
            return variable.value;
        }

        if (parent != null) {
            return parent.get(name);
        }

        throw new IllegalStateException(
            "Variable '" + name + "' is not declared."
        );
    }

    public void assign(String name, Object value) {
        String key = normalize(name);
        Variable variable = variables.get(key);

        if (variable != null) {
            variable.value = validateValue(
                name,
                variable.descriptor,
                value
            );
            return;
        }

        if (parent != null && parent.isDeclared(name)) {
            parent.assign(name, value);
            return;
        }

        throw new IllegalStateException(
            "Variable '" + name + "' is not declared."
        );
    }

    public boolean isDeclared(String name) {
        return variables.containsKey(normalize(name))
            || (parent != null && parent.isDeclared(name));
    }

    private Object defaultValue(DataTypeDescriptor descriptor) {
        return switch (descriptor.getType()) {
            case INT -> 0;
            case CHAR -> descriptor.getLength() == null
                ? ""
                : " ".repeat(descriptor.getLength());
            case VARCHAR -> "";
            case PACKED, ZONED ->
                BigDecimal.ZERO.setScale(descriptor.getScale());
            default -> throw new IllegalArgumentException(
                "Runtime support not implemented for type: "
                    + descriptor.getType()
            );
        };
    }

    public Object validate(
            String name,
            DataTypeDescriptor descriptor,
            Object value) {
        return validateValue(name, descriptor, value);
    }
    private Object validateValue(
            String name,
            DataTypeDescriptor descriptor,
            Object value) {

        if (value == null) {
            throw new IllegalArgumentException(
                "Variable '" + name + "' cannot contain null."
            );
        }

        return switch (descriptor.getType()) {
            case INT -> validateInteger(name, value);
            case CHAR, VARCHAR -> validateString(name, descriptor, value);
            case PACKED, ZONED -> validateDecimal(name, descriptor, value);
            default -> throw new IllegalArgumentException(
                "Runtime support not implemented for type: "
                    + descriptor.getType()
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

    private BigDecimal validateDecimal(
            String name,
            DataTypeDescriptor descriptor,
            Object value) {

        BigDecimal decimal;

        if (value instanceof BigDecimal bigDecimal) {
            decimal = bigDecimal;
        } else if (value instanceof Byte
                || value instanceof Short
                || value instanceof Integer
                || value instanceof Long) {
            decimal = BigDecimal.valueOf(((Number) value).longValue());
        } else if (value instanceof Number number) {
            try {
                decimal = new BigDecimal(number.toString());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException(
                    "Variable '" + name + "' requires a finite decimal value.",
                    exception
                );
            }
        } else {
            throw new IllegalArgumentException(
                "Variable '" + name + "' requires a numeric decimal value."
            );
        }

        int scale = descriptor.getScale();
        int precision = descriptor.getPrecision();

        try {
            BigDecimal normalized =
                decimal.setScale(scale, RoundingMode.UNNECESSARY);

            if (normalized.precision() > precision) {
                throw new IllegalArgumentException(
                    "Value for variable '" + name
                        + "' exceeds declared precision " + precision + "."
                );
            }

            return normalized;

        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                "Value for variable '" + name
                    + "' exceeds declared scale " + scale
                    + " and requires rounding.",
                exception
            );
        }
    }

    private Object validateString(
            String name,
            DataTypeDescriptor descriptor,
            Object value) {

        if (!(value instanceof String stringValue)) {
            throw new IllegalArgumentException(
                "Variable '" + name + "' requires a string value."
            );
        }

        Integer length = descriptor.getLength();

        if (length != null && stringValue.length() > length) {
            throw new IllegalArgumentException(
                "Value for variable '" + name
                    + "' exceeds declared length " + length + "."
            );
        }

        if (descriptor.getType() == TokenType.CHAR && length != null) {
            return stringValue + " ".repeat(length - stringValue.length());
        }

        return stringValue;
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