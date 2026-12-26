package com.mathcompiler.exception;

import com.mathcompiler.model.CompileResponse;
import com.mathcompiler.model.CompilerError;
import com.mathcompiler.model.SemanticResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Converts unexpected backend exceptions into structured JSON error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<CompileResponse> handleBadJson(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse(
                "INPUT",
                "INVALID_REQUEST",
                "Invalid JSON request body."
        ));
    }

    @ExceptionHandler(MathCompilerException.class)
    public ResponseEntity<CompileResponse> handleCompilerException(MathCompilerException ex) {
        return ResponseEntity.ok(new CompileResponse(
                false,
                "FAILED",
                ex.getCategory(),
                "",
                List.of(),
                null,
                null,
                new SemanticResult(false, "FAILED", List.of(), List.of(), List.of()),
                List.of(),
                List.of(),
                List.of(),
                List.of(new CompilerError(ex.getCategory(), ex.getMessage(), ex.getLine(), ex.getColumn())),
                0L
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CompileResponse> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse(
                "INTERNAL",
                "INTERNAL",
                "Unexpected compiler error: " + (ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName())
        ));
    }

    private CompileResponse errorResponse(String stage, String category, String message) {
        return new CompileResponse(
                false,
                "FAILED",
                stage,
                "",
                List.of(),
                null,
                null,
                new SemanticResult(false, "SKIPPED", List.of(), List.of(), List.of()),
                List.of(),
                List.of(),
                List.of(),
                List.of(new CompilerError(category, message, 0, 0)),
                0L
        );
    }
}
