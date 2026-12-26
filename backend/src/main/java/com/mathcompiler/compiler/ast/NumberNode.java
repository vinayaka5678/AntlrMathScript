package com.mathcompiler.compiler.ast;

import com.mathcompiler.compiler.NumberFormatter;
import java.util.List;

/**
 * AST leaf node representing an integer or decimal numeric literal.
 */
public final class NumberNode implements AstNode {

    private final double value;
    private final String raw;
    private final int line;
    private final int column;

    public NumberNode(double value, String raw, int line, int column) {
        this.value = value;
        this.raw = raw;
        this.line = line;
        this.column = column;
    }

    public double getValue() {
        return value;
    }

    public String getRaw() {
        return raw;
    }

    @Override
    public String getNodeType() {
        return "NumberNode";
    }

    @Override
    public String getLabel() {
        return NumberFormatter.format(value);
    }

    @Override
    public int getLine() {
        return line;
    }

    @Override
    public int getColumn() {
        return column;
    }

    @Override
    public List<AstNode> getChildren() {
        return List.of();
    }
}
