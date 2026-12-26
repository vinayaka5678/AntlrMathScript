package com.mathcompiler.compiler.ast;

import java.util.List;

/**
 * Base interface for all Abstract Syntax Tree (AST) nodes in MathCompiler.
 * Exposes a uniform shape for both compiler visitors and JSON tree visualization.
 */
public sealed interface AstNode permits
        ProgramNode,
        DeclarationNode,
        AssignmentNode,
        PrintNode,
        NumberNode,
        VariableNode,
        BinaryExpressionNode,
        UnaryExpressionNode {

    String getNodeType();

    String getLabel();

    int getLine();

    int getColumn();

    List<AstNode> getChildren();
}
