package com.mathcompiler.compiler.ast;

import java.util.List;

/**
 * AST node for PRINT statements: PRINT expression;
 */
public final class PrintNode implements AstNode {

    private final AstNode expression;
    private final int line;
    private final int column;

    public PrintNode(AstNode expression, int line, int column) {
        this.expression = expression;
        this.line = line;
        this.column = column;
    }

    public AstNode getExpression() {
        return expression;
    }

    @Override
    public String getNodeType() {
        return "PrintNode";
    }

    @Override
    public String getLabel() {
        return "PRINT";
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
        return List.of(expression);
    }
}
