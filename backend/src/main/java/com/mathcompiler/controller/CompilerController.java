package com.mathcompiler.controller;

import com.mathcompiler.model.CompileRequest;
import com.mathcompiler.model.CompileResponse;
import com.mathcompiler.service.CompilerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

/**
 * REST API controller exposing MathScript compilation and backend health endpoints.
 */
@RestController
@RequestMapping("/api/compiler")
public class CompilerController {

    private final CompilerService compilerService;

    public CompilerController(CompilerService compilerService) {
        this.compilerService = compilerService;
    }

    @PostMapping("/compile")
    public ResponseEntity<CompileResponse> compile(@RequestBody(required = false) CompileRequest request) {
        String sourceCode = (request != null) ? request.getSourceCode() : "";
        CompileResponse response = compilerService.compile(sourceCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "MathCompiler Backend",
                "language", "MathScript",
                "antlrVersion", "4.13.2",
                "javaVersion", System.getProperty("java.version"),
                "timestamp", Instant.now().toString()
        ));
    }
}
