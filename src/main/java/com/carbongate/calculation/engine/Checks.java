package com.carbongate.calculation.engine;

import java.math.BigDecimal;
import java.math.MathContext;

/** Small validation helpers shared by the engine's value objects. */
final class Checks {

    /** Precision used for all intermediate calculations. */
    static final MathContext MC = MathContext.DECIMAL64;

    private Checks() {
    }

    static void notBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }

    static void notNull(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " must not be null");
        }
    }

    static void nonNegative(BigDecimal value, String field) {
        notNull(value, field);
        if (value.signum() < 0) {
            throw new IllegalArgumentException(field + " must not be negative");
        }
    }

    static void positive(BigDecimal value, String field) {
        notNull(value, field);
        if (value.signum() <= 0) {
            throw new IllegalArgumentException(field + " must be positive");
        }
    }

    static void fraction(BigDecimal value, String field) {
        nonNegative(value, field);
        if (value.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(field + " must be between 0 and 1");
        }
    }
}
