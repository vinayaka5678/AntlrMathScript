package com.mathcompiler.compiler.ast;

import java.util.List;

/**
 * AST node for variable declarations: LET identifier = expression;
 */
public final class DeclarationNode implements AstNode {

    private final String name;
    private final AstNode expression;
    private final int line;
    private final int column;

    public DeclarationNode(String name, AstNode expression, int line, int column) {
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
        return "DeclarationNode";
    }

    @Override
    public String getLabel() {
        return "LET " + name;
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
