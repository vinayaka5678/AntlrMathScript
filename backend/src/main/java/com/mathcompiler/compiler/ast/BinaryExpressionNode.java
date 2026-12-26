package com.mathcompiler.compiler.ast;

import java.util.List;

/**
 * AST node representing a binary arithmetic operation (+, -, *, /, %, ^).
 */
public final class BinaryExpressionNode implements AstNode {

    private final String operator;
    private final AstNode left;
    private final AstNode right;
    private final int line;
    private final int column;

    public BinaryExpressionNode(String operator, AstNode left, AstNode right, int line, int column) {
        this.operator = operator;
        this.left = left;
        this.right = right;
        this.line = line;
        this.column = column;
    }

    public String getOperator() {
        return operator;
    }

    public AstNode getLeft() {
        return left;
    }

    public AstNode getRight() {
        return right;
    }

    @Override
    public String getNodeType() {
        return "BinaryExpressionNode";
    }

    @Override
    public String getLabel() {
        return operator;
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
        return List.of(left, right);
    }
}
