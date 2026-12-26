package com.mathcompiler.compiler;

import java.math.BigDecimal;

/**
 * Formats double values cleanly for educational display (e.g., 70.0 -> "70", 4.20 -> "4.2").
 */
public final class NumberFormatter {

    private NumberFormatter() {
    }

    public static String format(double value) {
        if (Double.isNaN(value)) {
            return "NaN";
        }
        if (Double.isInfinite(value)) {
            return value > 0 ? "Infinity" : "-Infinity";
        }
        // Normalize -0.0 to 0.0
        double normalized = (value == 0.0) ? 0.0 : value;
        if (normalized == Math.rint(normalized) && Math.abs(normalized) < 1e15) {
            return BigDecimal.valueOf((long) normalized).toPlainString();
        }
        return BigDecimal.valueOf(normalized).stripTrailingZeros().toPlainString();
    }
}
