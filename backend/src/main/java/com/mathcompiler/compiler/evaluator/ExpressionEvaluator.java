package com.mathcompiler.compiler.evaluator;

import com.mathcompiler.compiler.NumberFormatter;
import com.mathcompiler.compiler.ast.*;
import com.mathcompiler.exception.MathCompilerException;
import com.mathcompiler.model.SymbolEntry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Evaluates a validated MathScript AST using an in-memory variable environment.
 */
public class ExpressionEvaluator {

    public record EvaluationResult(List<String> output, List<SymbolEntry> symbols) {
    }

    public EvaluationResult evaluate(ProgramNode program, List<SymbolEntry> semanticSymbols) {
        Map<String, Double> env = new LinkedHashMap<>();
        Map<String, Integer> declaredLines = new LinkedHashMap<>();
        Map<String, Boolean> usedFlags = new LinkedHashMap<>();

        if (semanticSymbols != null) {
            for (SymbolEntry entry : semanticSymbols) {
                declaredLines.put(entry.name(), entry.declaredLine());
                usedFlags.put(entry.name(), entry.used());
            }
        }

        List<String> output = new ArrayList<>();

        for (AstNode stmt : program.getStatements()) {
            if (stmt instanceof DeclarationNode decl) {
                if (env.containsKey(decl.getName())) {
                    throw new MathCompilerException(
                            "SEMANTIC",
                            "Duplicate declaration: variable '" + decl.getName() + "' is already declared.",
                            decl.getLine(),
                            decl.getColumn()
                    );
                }
                double val = evaluateExpression(decl.getExpression(), env);
                env.put(decl.getName(), val);
                declaredLines.putIfAbsent(decl.getName(), decl.getLine());
            } else if (stmt instanceof AssignmentNode assign) {
                if (!env.containsKey(assign.getName())) {
                    throw new MathCompilerException(
                            "SEMANTIC",
                            "Undefined variable: '" + assign.getName() + "' is not declared.",
                            assign.getLine(),
                            assign.getColumn()
                    );
                }
                double val = evaluateExpression(assign.getExpression(), env);
                env.put(assign.getName(), val);
            } else if (stmt instanceof PrintNode print) {
                double val = evaluateExpression(print.getExpression(), env);
                output.add(NumberFormatter.format(val));
            }
        }

        List<SymbolEntry> finalSymbols = new ArrayList<>();
        for (Map.Entry<String, Double> entry : env.entrySet()) {
            String name = entry.getKey();
            finalSymbols.add(new SymbolEntry(
                    name,
                    "NUMBER",
                    NumberFormatter.format(entry.getValue()),
                    declaredLines.getOrDefault(name, 0),
                    true,
                    usedFlags.getOrDefault(name, false)
            ));
        }

        return new EvaluationResult(output, finalSymbols);
    }

    private double evaluateExpression(AstNode node, Map<String, Double> env) {
        if (node instanceof NumberNode num) {
            return num.getValue();
        }
        if (node instanceof VariableNode var) {
            Double val = env.get(var.getName());
            if (val == null) {
                throw new MathCompilerException(
                        "SEMANTIC",
                        "Undefined variable: '" + var.getName() + "' has not been declared.",
                        var.getLine(),
                        var.getColumn()
                );
            }
            return val;
        }
        if (node instanceof UnaryExpressionNode unary) {
            double operand = evaluateExpression(unary.getOperand(), env);
            return switch (unary.getOperator()) {
                case "+" -> operand;
                case "-" -> -operand;
                default -> throw new MathCompilerException(
                        "RUNTIME",
                        "Unsupported unary operator: " + unary.getOperator(),
                        unary.getLine(),
                        unary.getColumn()
                );
            };
        }
        if (node instanceof BinaryExpressionNode bin) {
            double left = evaluateExpression(bin.getLeft(), env);
            double right = evaluateExpression(bin.getRight(), env);
            double result = switch (bin.getOperator()) {
                case "+" -> left + right;
                case "-" -> left - right;
                case "*" -> left * right;
                case "/" -> {
                    if (right == 0.0) {
                        throw new MathCompilerException(
                                "SEMANTIC",
                                "Division by zero detected.",
                                bin.getLine(),
                                bin.getColumn()
                        );
                    }
                    yield left / right;
                }
                case "%" -> {
                    if (right == 0.0) {
                        throw new MathCompilerException(
                                "SEMANTIC",
                                "Modulus by zero detected.",
                                bin.getLine(),
                                bin.getColumn()
                        );
                    }
                    yield left % right;
                }
                case "^" -> Math.pow(left, right);
                default -> throw new MathCompilerException(
                        "RUNTIME",
                        "Unsupported binary operator: " + bin.getOperator(),
                        bin.getLine(),
                        bin.getColumn()
                );
            };
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new MathCompilerException(
                        "RUNTIME",
                        "Invalid mathematical operation: result is undefined or overflows.",
                        bin.getLine(),
                        bin.getColumn()
                );
            }
            return result;
        }
        throw new MathCompilerException(
                "RUNTIME",
                "Unsupported AST node: " + node.getNodeType(),
                node.getLine(),
                node.getColumn()
        );
    }
}
