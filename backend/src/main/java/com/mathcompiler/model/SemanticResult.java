package com.mathcompiler.model;

import java.util.List;

/**
 * Result of the semantic analysis stage.
 */
public record SemanticResult(
        boolean success,
        String status,
        List<SymbolEntry> symbols,
        List<CompilerError> errors,
        List<String> warnings
) {
}
