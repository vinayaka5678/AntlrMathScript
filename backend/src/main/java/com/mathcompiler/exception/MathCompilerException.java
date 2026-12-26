package com.mathcompiler.exception;

/**
 * Runtime exception carrying compiler error metadata (category, line, column).
 */
public class MathCompilerException extends RuntimeException {

    private final String category;
    private final int line;
    private final int column;

    public MathCompilerException(String category, String message, int line, int column) {
        super(message);
        this.category = category;
        this.line = line;
        this.column = column;
    }

    public String getCategory() {
        return category;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }
}
