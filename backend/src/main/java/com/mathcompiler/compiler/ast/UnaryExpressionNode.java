package com.mathcompiler.compiler.ast;

import java.util.List;

/**
 * AST node representing a unary prefix operation (+ or -).
 */
public final class UnaryExpressionNode implements AstNode {

    private final String operator;
    private final AstNode operand;
    private final int line;
    private final int column;

    public UnaryExpressionNode(String operator, AstNode operand, int line, int column) {
        this.operator = operator;
        this.operand = operand;
        this.line = line;
        this.column = column;
    }

    public String getOperator() {
        return operator;
    }

    public AstNode getOperand() {
        return operand;
    }

    @Override
    public String getNodeType() {
        return "UnaryExpressionNode";
    }

    @Override
    public String getLabel() {
        return "Unary " + operator;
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
        return List.of(operand);
    }
}
