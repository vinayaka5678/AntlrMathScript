package com.mathcompiler.model;

import java.util.List;

/**
 * Serializable representation of a node in the ANTLR parse tree.
 * nodeType is either "RULE" (grammar rule) or "TOKEN" (terminal token).
 */
public record ParseTreeNode(
        String name,
        String nodeType,
        String text,
        int line,
        int column,
        List<ParseTreeNode> children
) {
}
