package com.mathcompiler.compiler.ast;

import java.util.List;

/**
 * AST node for variable assignments: identifier = expression;
 */
public final class AssignmentNode implements AstNode {

    private final String name;
    private final AstNode expression;
    private final int line;
    private final int column;

    public AssignmentNode(String name, AstNode expression, int line, int column) {
        this.name = name;
        this.expression = expression;
        this.line = line;
        this.column = column;
    }

    public String getName() {
        return name;
    }

    public AstNode getExpression() {
        return expression;
    }

    @Override
    public String getNodeType() {
        return "AssignmentNode";
    }

    @Override
    public String getLabel() {
        return "Assign " + name;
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
        return List.of(new VariableNode(name, line, column), expression);
    }
}
