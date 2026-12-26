package com.mathcompiler.model;

/**
 * Represents an entry in the compiler symbol table.
 */
public record SymbolEntry(
        String name,
        String type,
        String value,
        int declaredLine,
        boolean initialized,
        boolean used
) {
}
