package com.mathcompiler.model;

import com.mathcompiler.compiler.ast.AstNode;
import java.util.List;

/**
 * Complete compilation pipeline result returned by POST /api/compiler/compile.
 */
public record CompileResponse(
        boolean success,
        String status,
        String failedStage,
        String sourceCode,
        List<TokenInfo> tokens,
        ParseTreeNode parseTree,
        AstNode ast,
        SemanticResult semantic,
        List<SymbolEntry> symbolTable,
        List<String> tac,
        List<String> output,
        List<CompilerError> errors,
        long durationMs
) {
}
