package com.mathcompiler.compiler.tac;

import com.mathcompiler.compiler.NumberFormatter;
import com.mathcompiler.compiler.ast.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates Three-Address Code (TAC) directly from the MathScript AST.
 * Temporary variables (t1, t2, t3, ...) are reset for every compilation.
 */
public class TacGenerator {

    private int tempCounter;
    private List<String> instructions;

    public List<String> generate(ProgramNode program) {
        this.tempCounter = 0;
        this.instructions = new ArrayList<>();

        for (AstNode stmt : program.getStatements()) {
            generateStatement(stmt);
        }
        return List.copyOf(instructions);
    }

    private void generateStatement(AstNode stmt) {
        if (stmt instanceof DeclarationNode decl) {
            String valueRef = generateExpression(decl.getExpression());
            instructions.add(decl.getName() + " = " + valueRef);
        } else if (stmt instanceof AssignmentNode assign) {
            String valueRef = generateExpression(assign.getExpression());
            instructions.add(assign.getName() + " = " + valueRef);
        } else if (stmt instanceof PrintNode print) {
            String valueRef = generateExpression(print.getExpression());
            instructions.add("PRINT " + valueRef);
        }
    }

    private String generateExpression(AstNode node) {
        if (node instanceof NumberNode num) {
            return NumberFormatter.format(num.getValue());
        }
        if (node instanceof VariableNode var) {
            return var.getName();
        }
        if (node instanceof UnaryExpressionNode unary) {
            String operand = generateExpression(unary.getOperand());
            String temp = nextTemp();
            instructions.add(temp + " = " + unary.getOperator() + operand);
            return temp;
        }
        if (node instanceof BinaryExpressionNode bin) {
            String left = generateExpression(bin.getLeft());
            String right = generateExpression(bin.getRight());
            String temp = nextTemp();
            instructions.add(temp + " = " + left + " " + bin.getOperator() + " " + right);
            return temp;
        }
        throw new IllegalStateException("Unsupported AST node for TAC generation: " + node.getNodeType());
    }

    private String nextTemp() {
        tempCounter++;
        return "t" + tempCounter;
    }
}
