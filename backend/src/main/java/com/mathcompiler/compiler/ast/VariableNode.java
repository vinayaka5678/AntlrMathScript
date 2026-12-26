package com.mathcompiler.compiler.ast;

import java.util.List;

/**
 * AST leaf node representing a variable identifier.
 */
public final class VariableNode implements AstNode {

    private final String name;
    private final int line;
    private final int column;

    public VariableNode(String name, int line, int column) {
        this.name = name;
        this.line = line;
        this.column = column;
    }

    public String getName() {
        return name;
    }

    @Override
    public String getNodeType() {
        return "VariableNode";
    }

    @Override
    public String getLabel() {
        return name;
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
