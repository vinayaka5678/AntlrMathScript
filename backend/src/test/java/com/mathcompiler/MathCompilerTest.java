package com.mathcompiler;

import com.mathcompiler.model.CompileResponse;
import com.mathcompiler.service.CompilerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MathCompilerTest {

    private final CompilerService compilerService = new CompilerService();

    @Autowired
    private MockMvc mockMvc;

    // 1. 10 + 20 * 5 = 110
    @Test
    void testMultiplicationPrecedence() {
        CompileResponse res = compilerService.compile("PRINT 10 + 20 * 5;");
        assertTrue(res.success());
        assertEquals(List.of("110"), res.output());
        assertEquals(List.of("t1 = 20 * 5", "t2 = 10 + t1", "PRINT t2"), res.tac());
    }

    // 2. (10 + 20) * 5 = 150
    @Test
    void testParenthesesPrecedence() {
        CompileResponse res = compilerService.compile("PRINT (10 + 20) * 5;");
        assertTrue(res.success());
        assertEquals(List.of("150"), res.output());
    }

    // 3. 2 ^ 3 ^ 2 = 512 (right associative)
    @Test
    void testExponentiationRightAssociative() {
        CompileResponse res = compilerService.compile("LET a = 2 ^ 3 ^ 2; PRINT a;");
        assertTrue(res.success());
        assertEquals(List.of("512"), res.output());
        assertEquals(List.of("t1 = 3 ^ 2", "t2 = 2 ^ t1", "a = t2", "PRINT a"), res.tac());
    }

    // 4. -2^2 = -4
    @Test
    void testUnaryMinusLowerThanExponentiation() {
        CompileResponse res = compilerService.compile("LET a = -2^2; PRINT a;");
        assertTrue(res.success());
        assertEquals(List.of("-4"), res.output());
    }

    // 5. (-2)^2 = 4
    @Test
    void testParenthesizedNegativeExponentiation() {
        CompileResponse res = compilerService.compile("LET b = (-2)^2; PRINT b;");
        assertTrue(res.success());
        assertEquals(List.of("4"), res.output());
    }

    // 6. 10 % 3 = 1
    @Test
    void testModulus() {
        CompileResponse res = compilerService.compile("PRINT 10 % 3;");
        assertTrue(res.success());
        assertEquals(List.of("1"), res.output());
    }

    // 7. Decimal arithmetic
    @Test
    void testDecimalArithmetic() {
        CompileResponse res = compilerService.compile("LET a = 10.5; LET b = 2.5; PRINT a / b;");
        assertTrue(res.success());
        assertEquals(List.of("4.2"), res.output());
    }

    // 8. Variable declaration
    @Test
    void testVariableDeclaration() {
        CompileResponse res = compilerService.compile("LET x = 42;");
        assertTrue(res.success());
        assertEquals(1, res.symbolTable().size());
        assertEquals("x", res.symbolTable().get(0).name());
        assertEquals("42", res.symbolTable().get(0).value());
    }

    // 9. Variable assignment
    @Test
    void testVariableAssignment() {
        CompileResponse res = compilerService.compile("LET x = 10; x = x + 15; PRINT x;");
        assertTrue(res.success());
        assertEquals(List.of("25"), res.output());
        assertEquals("25", res.symbolTable().get(0).value());
    }

    // 10. PRINT statement
    @Test
    void testPrintStatement() {
        CompileResponse res = compilerService.compile("PRINT +7;");
        assertTrue(res.success());
        assertEquals(List.of("7"), res.output());
    }

    // 11. Multiple statements (and exact final demonstration program)
    @Test
    void testFinalDemonstrationProgram() {
        String code = """
                LET a = 10 + 20 * (5 - 2);
                LET b = a ^ 2;
                PRINT b;
                """;
        CompileResponse res = compilerService.compile(code);
        assertTrue(res.success());
        assertEquals("SUCCESS", res.status());
        assertEquals(List.of("4900"), res.output());
        assertEquals(List.of(
                "t1 = 5 - 2",
                "t2 = 20 * t1",
                "t3 = 10 + t2",
                "a = t3",
                "t4 = a ^ 2",
                "b = t4",
                "PRINT b"
        ), res.tac());
        assertNotNull(res.parseTree());
        assertNotNull(res.ast());
        assertFalse(res.tokens().isEmpty());
    }

    // 12. Undefined variable error
    @Test
    void testUndefinedVariableError() {
        CompileResponse res = compilerService.compile("PRINT unknownVar;");
        assertFalse(res.success());
        assertEquals("SEMANTIC", res.failedStage());
        assertEquals("SEMANTIC", res.errors().get(0).category());
    }

    // 13. Duplicate declaration error
    @Test
    void testDuplicateDeclarationError() {
        CompileResponse res = compilerService.compile("LET a = 10; LET a = 20;");
        assertFalse(res.success());
        assertEquals("SEMANTIC", res.failedStage());
        assertEquals("SEMANTIC", res.errors().get(0).category());
    }

    // 14. Division by zero
    @Test
    void testDivisionByZero() {
        CompileResponse res = compilerService.compile("LET x = 5 - 5; PRINT 10 / x;");
        assertFalse(res.success());
        assertEquals("SEMANTIC", res.failedStage());
        assertTrue(res.errors().get(0).message().toLowerCase().contains("division by zero"));
    }

    // 15. Modulus by zero
    @Test
    void testModulusByZero() {
        CompileResponse res = compilerService.compile("PRINT 10 % 0;");
        assertFalse(res.success());
        assertEquals("SEMANTIC", res.failedStage());
        assertTrue(res.errors().get(0).message().toLowerCase().contains("modulus by zero"));
    }

    // 16. Missing operand
    @Test
    void testMissingOperand() {
        CompileResponse res = compilerService.compile("LET a = 10 + ;");
        assertFalse(res.success());
        assertEquals("SYNTAX", res.failedStage());
        assertEquals("SYNTAX", res.errors().get(0).category());
    }

    // 17. Unbalanced parentheses
    @Test
    void testUnbalancedParentheses() {
        CompileResponse res = compilerService.compile("PRINT (10 + 20;");
        assertFalse(res.success());
        assertEquals("SYNTAX", res.failedStage());
        assertEquals("SYNTAX", res.errors().get(0).category());
    }

    // 18. Invalid character (lexical error)
    @Test
    void testInvalidCharacterLexicalError() {
        CompileResponse res = compilerService.compile("LET a = 10 @ 5;");
        assertFalse(res.success());
        assertEquals("LEXICAL", res.failedStage());
        assertEquals("LEXICAL", res.errors().get(0).category());
    }

    // Additional API integration checks
    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/compiler/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.antlrVersion").value("4.13.2"));
    }

    @Test
    void testCompileEndpoint() throws Exception {
        mockMvc.perform(post("/api/compiler/compile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceCode\":\"LET a = 10 + 20 * (5 - 2); PRINT a;\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.output[0]").value("70"))
                .andExpect(jsonPath("$.tokens[0].type").value("LET"))
                .andExpect(jsonPath("$.ast.nodeType").value("ProgramNode"));
    }
}
