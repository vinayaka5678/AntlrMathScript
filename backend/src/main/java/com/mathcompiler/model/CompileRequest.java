package com.mathcompiler.model;

/**
 * Request body for POST /api/compiler/compile.
 */
public class CompileRequest {

    private String sourceCode;

    public CompileRequest() {
    }

    public CompileRequest(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }
}
