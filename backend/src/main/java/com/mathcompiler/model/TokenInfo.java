package com.mathcompiler.model;

/**
 * Represents a single token emitted by the ANTLR-generated MathScriptLexer.
 */
public record TokenInfo(
        int index,
        String type,
        String lexeme,
        int line,
        int column
) {
}
