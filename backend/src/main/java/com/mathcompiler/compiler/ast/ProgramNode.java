package com.mathcompiler.compiler.ast;

import java.util.Collections;
import java.util.List;

/**
 * Root node representing an entire MathScript program.
 */
public final class ProgramNode implements AstNode {

    private final List<AstNode> statements;
    private final int line;
    private final int column;

    public ProgramNode(List<AstNode> statements, int line, int column) {
        this.statements = Collections.unmodifiableList(statements);
        this.line = line;
        this.column = column;
    }

    public List<AstNode> getStatements() {
        return statements;
    }

    @Override
    public String getNodeType() {
        return "ProgramNode";
    }

    @Override
    public String getLabel() {
        return "Program";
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
        return statements;
    }
}
