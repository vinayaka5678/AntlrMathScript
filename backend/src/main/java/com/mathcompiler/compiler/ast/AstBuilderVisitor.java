package com.mathcompiler.compiler.ast;

import com.mathcompiler.compiler.parser.MathScriptBaseVisitor;
import com.mathcompiler.compiler.parser.MathScriptParser;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

/**
 * Visits the ANTLR4 parse tree produced by MathScriptParser and constructs
 * a clean Abstract Syntax Tree (AST) without syntactic noise (semicolons,
 * parentheses, wrapper rules).
 */
public class AstBuilderVisitor extends MathScriptBaseVisitor<AstNode> {

    @Override
    public AstNode visitProgram(MathScriptParser.ProgramContext ctx) {
        List<AstNode> statements = new ArrayList<>();
        for (MathScriptParser.StatementContext stmtCtx : ctx.statement()) {
            statements.add(visit(stmtCtx));
        }
        Token start = ctx.getStart();
        return new ProgramNode(statements, line(start), col(start));
    }

    @Override
    public AstNode visitStatement(MathScriptParser.StatementContext ctx) {
        return visit(ctx.getChild(0));
    }

    @Override
    public AstNode visitDeclarationStatement(MathScriptParser.DeclarationStatementContext ctx) {
        String name = ctx.IDENTIFIER().getText();
        AstNode expr = visit(ctx.expression());
        Token start = ctx.getStart();
        return new DeclarationNode(name, expr, line(start), col(start));
    }

    @Override
    public AstNode visitAssignmentStatement(MathScriptParser.AssignmentStatementContext ctx) {
        String name = ctx.IDENTIFIER().getText();
        AstNode expr = visit(ctx.expression());
        Token idToken = ctx.IDENTIFIER().getSymbol();
        return new AssignmentNode(name, expr, line(idToken), col(idToken));
    }

    @Override
    public AstNode visitPrintStatement(MathScriptParser.PrintStatementContext ctx) {
        AstNode expr = visit(ctx.expression());
        Token start = ctx.getStart();
        return new PrintNode(expr, line(start), col(start));
    }

    @Override
    public AstNode visitExpression(MathScriptParser.ExpressionContext ctx) {
        return visit(ctx.additiveExpr());
    }

    @Override
    public AstNode visitAdditiveExpr(MathScriptParser.AdditiveExprContext ctx) {
        AstNode result = visit(ctx.multiplicativeExpr(0));
        for (int i = 1; i < ctx.multiplicativeExpr().size(); i++) {
            Token opToken = (Token) ctx.getChild(2 * i - 1).getPayload();
            AstNode right = visit(ctx.multiplicativeExpr(i));
            result = new BinaryExpressionNode(opToken.getText(), result, right, line(opToken), col(opToken));
        }
        return result;
    }

    @Override
    public AstNode visitMultiplicativeExpr(MathScriptParser.MultiplicativeExprContext ctx) {
        AstNode result = visit(ctx.unaryExpr(0));
        for (int i = 1; i < ctx.unaryExpr().size(); i++) {
            Token opToken = (Token) ctx.getChild(2 * i - 1).getPayload();
            AstNode right = visit(ctx.unaryExpr(i));
            result = new BinaryExpressionNode(opToken.getText(), result, right, line(opToken), col(opToken));
        }
        return result;
    }

    @Override
    public AstNode visitUnaryOpExpr(MathScriptParser.UnaryOpExprContext ctx) {
        Token opToken = ctx.op;
        AstNode operand = visit(ctx.unaryExpr());
        return new UnaryExpressionNode(opToken.getText(), operand, line(opToken), col(opToken));
    }

    @Override
    public AstNode visitPowerDelegateExpr(MathScriptParser.PowerDelegateExprContext ctx) {
        return visit(ctx.powerExpr());
    }

    @Override
    public AstNode visitPowerExpr(MathScriptParser.PowerExprContext ctx) {
        AstNode base = visit(ctx.primaryExpr());
        if (ctx.POW() != null) {
            Token opToken = ctx.POW().getSymbol();
            AstNode exponent = visit(ctx.unaryExpr());
            return new BinaryExpressionNode("^", base, exponent, line(opToken), col(opToken));
        }
        return base;
    }

    @Override
    public AstNode visitParenExpr(MathScriptParser.ParenExprContext ctx) {
        // Parentheses only affect grouping during parsing; unwrap them in the AST.
        return visit(ctx.expression());
    }

    @Override
    public AstNode visitNumberExpr(MathScriptParser.NumberExprContext ctx) {
        Token token = ctx.NUMBER().getSymbol();
        String raw = token.getText();
        double value = Double.parseDouble(raw);
        return new NumberNode(value, raw, line(token), col(token));
    }

    @Override
    public AstNode visitVariableExpr(MathScriptParser.VariableExprContext ctx) {
        Token token = ctx.IDENTIFIER().getSymbol();
        return new VariableNode(token.getText(), line(token), col(token));
    }

    private int line(Token token) {
        return token != null ? token.getLine() : 0;
    }

    private int col(Token token) {
        return token != null ? token.getCharPositionInLine() + 1 : 0;
    }
}
