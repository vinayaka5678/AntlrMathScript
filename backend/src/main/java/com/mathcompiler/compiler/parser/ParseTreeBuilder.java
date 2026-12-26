package com.mathcompiler.compiler.parser;

import com.mathcompiler.model.ParseTreeNode;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts an actual ANTLR4 ParseTree into a serializable ParseTreeNode hierarchy.
 */
public final class ParseTreeBuilder {

    private ParseTreeBuilder() {
    }

    public static ParseTreeNode build(ParseTree tree, Parser parser) {
        if (tree == null) {
            return null;
        }
        if (tree instanceof ErrorNode errorNode) {
            Token token = errorNode.getSymbol();
            return new ParseTreeNode(
                    "ERROR",
                    "TOKEN",
                    errorNode.getText(),
                    token != null ? token.getLine() : 0,
                    token != null ? token.getCharPositionInLine() + 1 : 0,
                    List.of()
            );
        }
        if (tree instanceof TerminalNode terminalNode) {
            Token token = terminalNode.getSymbol();
            String tokenName = parser.getVocabulary().getSymbolicName(token.getType());
            if (tokenName == null) {
                tokenName = parser.getVocabulary().getDisplayName(token.getType());
            }
            String text = token.getType() == Token.EOF ? "<EOF>" : terminalNode.getText();
            return new ParseTreeNode(
                    tokenName,
                    "TOKEN",
                    text,
                    token.getLine(),
                    token.getCharPositionInLine() + 1,
                    List.of()
            );
        }
        if (tree instanceof RuleNode ruleNode) {
            int ruleIndex = ruleNode.getRuleContext().getRuleIndex();
            String ruleName = parser.getRuleNames()[ruleIndex];
            int line = 0;
            int column = 0;
            if (ruleNode.getRuleContext() instanceof org.antlr.v4.runtime.ParserRuleContext ctx
                    && ctx.getStart() != null) {
                line = ctx.getStart().getLine();
                column = ctx.getStart().getCharPositionInLine() + 1;
            }
            List<ParseTreeNode> children = new ArrayList<>();
            for (int i = 0; i < tree.getChildCount(); i++) {
                children.add(build(tree.getChild(i), parser));
            }
            return new ParseTreeNode(ruleName, "RULE", null, line, column, children);
        }
        return new ParseTreeNode(tree.getText(), "TOKEN", tree.getText(), 0, 0, List.of());
    }
}
