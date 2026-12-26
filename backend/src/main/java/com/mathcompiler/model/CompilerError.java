package com.mathcompiler.model;

/**
 * Represents a structured compiler error with its stage category and source location.
 */
public record CompilerError(
        String category,
        String message,
        int line,
        int column
) {
}
