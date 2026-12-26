package com.mathcompiler.compiler.semantic;

import com.mathcompiler.compiler.ast.*;
import com.mathcompiler.model.CompilerError;
import com.mathcompiler.model.SemanticResult;
import com.mathcompiler.model.SymbolEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Performs semantic analysis over the MathScript AST:
 * - Duplicate variable declarations
 * - Undefined variable usage
 * - Assignment to undeclared variables
 * - Division and modulus by zero (including variable/expression zero divisors)
 * - Invalid mathematical operations (NaN / Infinity)
 * - Unused variable warnings
 */
public class SemanticAnalyzer {

    public SemanticResult analyze(ProgramNode program) {
        SymbolTable table = new SymbolTable();
        List<CompilerError> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        for (AstNode stmt : program.getStatements()) {
            analyzeStatement(stmt, table, errors);
        }

        List<SymbolEntry> symbols = table.snapshot();
        for (SymbolEntry entry : symbols) {
            if (!entry.used()) {
                warnings.add("Variable '" + entry.name() + "' declared on line "
                        + entry.declaredLine() + " is never used.");
            }
        }

        boolean success = errors.isEmpty();
        String status = success ? "PASSED" : "FAILED";
        return new SemanticResult(success, status, symbols, errors, warnings);
    }

    private void analyzeStatement(AstNode stmt, SymbolTable table, List<CompilerError> errors) {
        if (stmt instanceof DeclarationNode decl) {
            Double value = analyzeExpression(decl.getExpression(), table, errors);
            if (table.contains(decl.getName())) {
                errors.add(new CompilerError(
                        "SEMANTIC",
                        "Duplicate declaration: variable '" + decl.getName() + "' is already declared.",
                        decl.getLine(),
                        decl.getColumn()
                ));
            } else {
                table.declare(decl.getName(), value, decl.getLine());
            }
        } else if (stmt instanceof AssignmentNode assign) {
            Double value = analyzeExpression(assign.getExpression(), table, errors);
            if (!table.contains(assign.getName())) {
                errors.add(new CompilerError(
                        "SEMANTIC",
                        "Undefined variable: cannot assign to undeclared variable '" + assign.getName() + "'. Use LET first.",
                        assign.getLine(),
                        assign.getColumn()
                ));
            } else {
                table.update(assign.getName(), value);
            }
        } else if (stmt instanceof PrintNode print) {
            analyzeExpression(print.getExpression(), table, errors);
        }
    }

    private Double analyzeExpression(AstNode node, SymbolTable table, List<CompilerError> errors) {
        if (node instanceof NumberNode num) {
            double val = num.getValue();
            if (!Double.isFinite(val)) {
                errors.add(new CompilerError(
                        "SEMANTIC",
                        "Invalid numeric literal: value is out of finite range.",
                        num.getLine(),
                        num.getColumn()
                ));
                return null;
            }
            return val;
        }
        if (node instanceof VariableNode var) {
            if (!table.contains(var.getName())) {
                errors.add(new CompilerError(
                        "SEMANTIC",
                        "Undefined variable: '" + var.getName() + "' has not been declared.",
                        var.getLine(),
                        var.getColumn()
                ));
                return null;
            }
            table.markUsed(var.getName());
            return table.getValue(var.getName());
        }
        if (node instanceof UnaryExpressionNode unary) {
            Double operand = analyzeExpression(unary.getOperand(), table, errors);
            if (operand == null) {
                return null;
            }
            return switch (unary.getOperator()) {
                case "+" -> operand;
                case "-" -> -operand;
                default -> {
                    errors.add(new CompilerError(
                            "SEMANTIC",
                            "Invalid unary operator: '" + unary.getOperator() + "'.",
                            unary.getLine(),
                            unary.getColumn()
                    ));
                    yield null;
                }
            };
        }
        if (node instanceof BinaryExpressionNode bin) {
            Double left = analyzeExpression(bin.getLeft(), table, errors);
            Double right = analyzeExpression(bin.getRight(), table, errors);
            if (right != null && right == 0.0) {
                if ("/".equals(bin.getOperator())) {
                    errors.add(new CompilerError(
                            "SEMANTIC",
                            "Division by zero detected.",
                            bin.getLine(),
                            bin.getColumn()
                    ));
                    return null;
                }
                if ("%".equals(bin.getOperator())) {
                    errors.add(new CompilerError(
                            "SEMANTIC",
                            "Modulus by zero detected.",
                            bin.getLine(),
                            bin.getColumn()
                    ));
                    return null;
                }
            }
            if (left == null || right == null) {
                return null;
            }
            double result = switch (bin.getOperator()) {
                case "+" -> left + right;
                case "-" -> left - right;
                case "*" -> left * right;
                case "/" -> left / right;
                case "%" -> left % right;
                case "^" -> Math.pow(left, right);
                default -> {
                    errors.add(new CompilerError(
                            "SEMANTIC",
                            "Invalid binary operator: '" + bin.getOperator() + "'.",
                            bin.getLine(),
                            bin.getColumn()
                    ));
                    yield Double.NaN;
                }
            };
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                errors.add(new CompilerError(
                        "SEMANTIC",
                        "Invalid mathematical operation: result is undefined or overflows numeric range.",
                        bin.getLine(),
                        bin.getColumn()
                ));
                return null;
            }
            return result;
        }
        return null;
    }
}
