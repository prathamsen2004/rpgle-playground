package com.rpgle.ast.statement;

import com.rpgle.token.TokenType;

import java.util.Objects;

public class DataTypeDescriptor {

    private final TokenType type;
    private final Integer length;
    private final Integer precision;
    private final Integer scale;

    public DataTypeDescriptor(
            TokenType type,
            Integer length,
            Integer precision,
            Integer scale) {

        this.type = Objects.requireNonNull(type);

        if (length != null && length <= 0) {
            throw new IllegalArgumentException(
                "Length must be greater than zero."
            );
        }

        if (precision != null && precision <= 0) {
            throw new IllegalArgumentException(
                "Precision must be greater than zero."
            );
        }

        if (scale != null && scale < 0) {
            throw new IllegalArgumentException(
                "Scale cannot be negative."
            );
        }

        if (precision != null && scale != null
                && scale > precision) {
            throw new IllegalArgumentException(
                "Scale cannot exceed precision."
            );
        }

        switch (type) {
            case INT:
            case CHAR:
            case VARCHAR:
                if (precision != null || scale != null) {
                    throw new IllegalArgumentException(
                        "This data type does not support precision or scale."
                    );
                }
                break;

            case PACKED:
            case ZONED:
                if (length != null) {
                    throw new IllegalArgumentException(
                        "PACKED and ZONED do not support length."
                    );
                }

                if (precision == null || scale == null) {
                    throw new IllegalArgumentException(
                        "PACKED and ZONED require precision and scale."
                    );
                }
                break;

            default:
                throw new IllegalArgumentException(
                    "Unsupported data type: " + type
                );
        }

        this.length = length;
        this.precision = precision;
        this.scale = scale;
    }

    public TokenType getType() {
        return type;
    }

    public Integer getLength() {
        return length;
    }

    public Integer getPrecision() {
        return precision;
    }

    public Integer getScale() {
        return scale;
    }
}