package com.mathcompiler.service;

import com.mathcompiler.compiler.ast.AstBuilderVisitor;
import com.mathcompiler.compiler.ast.ProgramNode;
import com.mathcompiler.compiler.evaluator.ExpressionEvaluator;
import com.mathcompiler.compiler.parser.ErrorCollectingListener;
import com.mathcompiler.compiler.parser.MathScriptLexer;
import com.mathcompiler.compiler.parser.MathScriptParser;
import com.mathcompiler.compiler.parser.ParseTreeBuilder;
import com.mathcompiler.compiler.semantic.SemanticAnalyzer;
import com.mathcompiler.compiler.tac.TacGenerator;
import com.mathcompiler.exception.MathCompilerException;
import com.mathcompiler.model.*;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrates the real MathScript compilation pipeline:
 * Source -> ANTLR Lexer -> Tokens -> ANTLR Parser -> Parse Tree
 *        -> AST -> Semantic Analysis -> TAC Generation -> Evaluation
 */
@Service
public class CompilerService {

    private final SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
    private final TacGenerator tacGenerator = new TacGenerator();
    private final ExpressionEvaluator evaluator = new ExpressionEvaluator();

    public CompileResponse compile(String sourceCode) {
        long startNanos = System.nanoTime();
        String source = sourceCode == null ? "" : sourceCode;

        if (source.isBlank()) {
            return new CompileResponse(
                    false,
                    "FAILED",
                    "INPUT",
                    source,
                    List.of(),
                    null,
                    null,
                    new SemanticResult(false, "SKIPPED", List.of(), List.of(), List.of()),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(new CompilerError("INPUT", "Source code is empty. Enter at least one MathScript statement.", 1, 1)),
                    elapsedMs(startNanos)
            );
        }

        // Stage 1: Lexical Analysis (ANTLR4 Lexer)
        MathScriptLexer lexer = new MathScriptLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        ErrorCollectingListener lexerErrors = new ErrorCollectingListener("LEXICAL");
        lexer.addErrorListener(lexerErrors);

        CommonTokenStream tokenStream = new CommonTokenStream(lexer);
        tokenStream.fill();

        List<TokenInfo> tokens = extractTokens(tokenStream, lexer);

        if (lexerErrors.hasErrors()) {
            return new CompileResponse(
                    false,
                    "FAILED",
                    "LEXICAL",
                    source,
                    tokens,
                    null,
                    null,
                    new SemanticResult(false, "SKIPPED", List.of(), List.of(), List.of()),
                    List.of(),
                    List.of(),
                    List.of(),
                    lexerErrors.getErrors(),
                    elapsedMs(startNanos)
            );
        }

        // Stage 2: Syntax Analysis & Parse Tree Generation (ANTLR4 Parser)
        MathScriptParser parser = new MathScriptParser(tokenStream);
        parser.removeErrorListeners();
        ErrorCollectingListener parserErrors = new ErrorCollectingListener("SYNTAX");
        parser.addErrorListener(parserErrors);

        ParseTree rawParseTree = parser.program();
        ParseTreeNode parseTreeNode = ParseTreeBuilder.build(rawParseTree, parser);

        if (parserErrors.hasErrors()) {
            return new CompileResponse(
                    false,
                    "FAILED",
                    "SYNTAX",
                    source,
                    tokens,
                    parseTreeNode,
                    null,
                    new SemanticResult(false, "SKIPPED", List.of(), List.of(), List.of()),
                    List.of(),
                    List.of(),
                    List.of(),
                    parserErrors.getErrors(),
                    elapsedMs(startNanos)
            );
        }

        // Stage 3: AST Construction from the real ANTLR ParseTree
        AstBuilderVisitor astBuilder = new AstBuilderVisitor();
        ProgramNode ast = (ProgramNode) astBuilder.visit(rawParseTree);

        // Stage 4: Semantic Analysis & Symbol Table
        SemanticResult semanticResult = semanticAnalyzer.analyze(ast);
        if (!semanticResult.success()) {
            return new CompileResponse(
                    false,
                    "FAILED",
                    "SEMANTIC",
                    source,
                    tokens,
                    parseTreeNode,
                    ast,
                    semanticResult,
                    semanticResult.symbols(),
                    List.of(),
                    List.of(),
                    semanticResult.errors(),
                    elapsedMs(startNanos)
            );
        }

        // Stage 5: Intermediate Code Generation (Three-Address Code from AST)
        List<String> tac = tacGenerator.generate(ast);

        // Stage 6: Expression Evaluation from AST
        try {
            ExpressionEvaluator.EvaluationResult evalResult = evaluator.evaluate(ast, semanticResult.symbols());
            SemanticResult finalSemantic = new SemanticResult(
                    true,
                    "PASSED",
                    evalResult.symbols(),
                    List.of(),
                    semanticResult.warnings()
            );
            return new CompileResponse(
                    true,
                    "SUCCESS",
                    null,
                    source,
                    tokens,
                    parseTreeNode,
                    ast,
                    finalSemantic,
                    evalResult.symbols(),
                    tac,
                    evalResult.output(),
                    List.of(),
                    elapsedMs(startNanos)
            );
        } catch (MathCompilerException ex) {
            CompilerError error = new CompilerError(ex.getCategory(), ex.getMessage(), ex.getLine(), ex.getColumn());
            return new CompileResponse(
                    false,
                    "FAILED",
                    "EVALUATION",
                    source,
                    tokens,
                    parseTreeNode,
                    ast,
                    semanticResult,
                    semanticResult.symbols(),
                    tac,
                    List.of(),
                    List.of(error),
                    elapsedMs(startNanos)
            );
        }
    }

    private List<TokenInfo> extractTokens(CommonTokenStream tokenStream, MathScriptLexer lexer) {
        List<TokenInfo> result = new ArrayList<>();
        int index = 1;
        for (Token token : tokenStream.getTokens()) {
            if (token.getType() == Token.EOF) {
                continue;
            }
            String tokenName = lexer.getVocabulary().getSymbolicName(token.getType());
            if (tokenName == null) {
                tokenName = lexer.getVocabulary().getDisplayName(token.getType());
            }
            result.add(new TokenInfo(
                    index++,
                    tokenName,
                    token.getText(),
                    token.getLine(),
                    token.getCharPositionInLine() + 1
            ));
        }
        return result;
    }

    private long elapsedMs(long startNanos) {
        return Math.max(0L, (System.nanoTime() - startNanos) / 1_000_000L);
    }
}
