# MathCompiler — Mathematical Expression Compiler and Visualizer

An educational Compiler Design web application built with **ANTLR 4.13.2**, **Java 25**, **Spring Boot 3.5.7**, and **React + Vite**.

MathCompiler compiles programs written in **MathScript** (a custom mathematical expression language) through a real end-to-end compiler pipeline and visually displays the output of every stage.

---

## Project Objectives

- Demonstrate genuine lexical and syntax analysis using an **ANTLR4** combined grammar (`MathScript.g4`).
- Construct a real **Abstract Syntax Tree (AST)** from the ANTLR parse tree.
- Enforce **operator precedence and associativity** (including right-associative exponentiation and unary minus vs. exponentiation).
- Perform **semantic analysis** with a symbol table and clear error categorization (Lexical, Syntax, Semantic).
- Generate **Three-Address Code (TAC)** dynamically from the AST.
- Evaluate the AST and display live execution results in a polished dark-themed dashboard.

---

## Technology Stack

### Backend
- **Java JDK 25.0.1**
- **ANTLR 4.13.2** (`antlr4-maven-plugin` + `antlr4-runtime`)
- **Apache Maven**
- **Spring Boot 3.5.7** (REST API + CORS + JUnit 5)

### Frontend
- **React 18**
- **Vite 6**
- **JavaScript / HTML5 / CSS3**
- **Lucide React** icons

---

## Compiler Architecture & Workflow

```text
SOURCE CODE (MathScript)
         │
         ▼
   ANTLR4 LEXER          ──► Token Table (type, lexeme, line, column)
         │
         ▼
   ANTLR4 PARSER         ──► Parse Tree (grammar rules & terminal tokens)
         │
         ▼
  AST CONSTRUCTION       ──► Abstract Syntax Tree (clean semantic nodes)
         │
         ▼
 SEMANTIC ANALYSIS       ──► Symbol Table + Errors & Warnings
         │
         ▼
   TAC GENERATION        ──► Three-Address Code (t1, t2, t3, ...)
         │
         ▼
EXPRESSION EVALUATOR     ──► Final Output & Variable Environment
```

Each stage consumes the real output of the previous stage. Compilation stops immediately at the failing stage whenever lexical, syntax, or semantic errors occur.

---

## MathScript Language Design

### Supported Statements
- **Variable Declaration:** `LET a = 10 + 20 * (5 - 2);`
- **Variable Assignment:** `a = a + 5;`
- **Print Statement:** `PRINT a;`

### Operator Precedence (Highest to Lowest)
1. Parentheses: `( expr )`
2. Exponentiation: `^` *(right-associative; binds tighter than unary)*
3. Unary prefix: `+`, `-`
4. Multiplicative: `*`, `/`, `%` *(left-associative)*
5. Additive: `+`, `-` *(left-associative)*

### Verified Precedence Examples
| Expression | Result | Reason |
|---|---|---|
| `10 + 20 * 5` | `110` | `*` before `+` |
| `(10 + 20) * 5` | `150` | Parentheses first |
| `2 ^ 3 ^ 2` | `512` | Right-associative: `2 ^ (3 ^ 2)` |
| `-2^2` | `-4` | `^` binds tighter than unary `-`: `-(2^2)` |
| `(-2)^2` | `4` | Parentheses override precedence |
| `10 % 3` | `1` | Modulus remainder |

---

## Folder Structure

```text
antlrprj/
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── antlr4/
│       │   │   └── MathScript.g4
│       │   ├── java/com/mathcompiler/
│       │   │   ├── MathCompilerApplication.java
│       │   │   ├── controller/
│       │   │   │   ├── CompilerController.java
│       │   │   │   └── CorsConfig.java
│       │   │   ├── service/
│       │   │   │   └── CompilerService.java
│       │   │   ├── compiler/
│       │   │   │   ├── NumberFormatter.java
│       │   │   │   ├── parser/
│       │   │   │   │   ├── ErrorCollectingListener.java
│       │   │   │   │   └── ParseTreeBuilder.java
│       │   │   │   ├── ast/
│       │   │   │   │   ├── AstNode.java
│       │   │   │   │   ├── AstBuilderVisitor.java
│       │   │   │   │   ├── ProgramNode.java
│       │   │   │   │   ├── DeclarationNode.java
│       │   │   │   │   ├── AssignmentNode.java
│       │   │   │   │   ├── PrintNode.java
│       │   │   │   │   ├── BinaryExpressionNode.java
│       │   │   │   │   ├── UnaryExpressionNode.java
│       │   │   │   │   ├── VariableNode.java
│       │   │   │   │   └── NumberNode.java
│       │   │   │   ├── semantic/
│       │   │   │   │   ├── SemanticAnalyzer.java
│       │   │   │   │   └── SymbolTable.java
│       │   │   │   ├── tac/
│       │   │   │   │   └── TacGenerator.java
│       │   │   │   └── evaluator/
│       │   │   │       └── ExpressionEvaluator.java
│       │   │   ├── model/
│       │   │   └── exception/
│       │   └── resources/
│       │       └── application.properties
│       └── test/
│           └── java/com/mathcompiler/
│               └── MathCompilerTest.java
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── App.jsx
        ├── main.jsx
        ├── index.css
        ├── api/compilerApi.js
        ├── data/samples.js
        └── components/
            ├── Header.jsx
            ├── PipelineBar.jsx
            ├── CodeEditor.jsx
            ├── StageTabs.jsx
            ├── TreeVisualizer.jsx
            └── ErrorPanel.jsx
```

---

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/compiler/health` | Returns backend health status, ANTLR version, and Java version. |
| `POST` | `/api/compiler/compile` | Compiles `{ "sourceCode": "..." }` and returns tokens, parse tree, AST, semantic result, symbol table, TAC, output, and errors. |

---

## Running Locally (Windows 11 PowerShell)

### 1. Start the Backend (`http://localhost:9080`)
Open a PowerShell terminal in `c:\Users\vinay\antlrprj`:

```powershell
cd backend
mvn clean package
java -jar target\mathcompiler-backend-1.0.0.jar
```

> **Tip:** Running from the packaged JAR avoids conflicts with IDE incremental compilers.  
> **Port Note:** Port `8080`–`8090` are currently occupied on this machine by `kfsnserv`, so the backend defaults to free port **`9080`**. To use another port (such as `8080` once free), set `$env:SERVER_PORT="8080"` before running the backend and `$env:VITE_API_BASE_URL="http://localhost:8080/api/compiler"` before running the frontend.

### 2. Start the Frontend (`http://localhost:5173`)
Open a **second** PowerShell terminal in `c:\Users\vinay\antlrprj`:

```powershell
cd frontend
npm install
npm run dev
```

*(You only need to run `npm install` once.)*

### 3. Open the Application
Visit: **http://localhost:5173**

---

## Running Automated Tests

```powershell
cd backend
mvn test
```

The test suite (`MathCompilerTest.java`) verifies all 18 compiler scenarios plus REST API integration tests:
- Operator precedence & parentheses (`10 + 20 * 5 = 110`, `(10 + 20) * 5 = 150`)
- Right-associative exponentiation (`2 ^ 3 ^ 2 = 512`)
- Unary minus vs. exponentiation (`-2^2 = -4`, `(-2)^2 = 4`)
- Modulus (`10 % 3 = 1`) and decimal arithmetic (`10.5 / 2.5 = 4.2`)
- Variable declaration, assignment, `PRINT`, and multi-statement programs
- Undefined variables, duplicate declarations, division/modulus by zero
- Missing operands, unbalanced parentheses, and invalid characters

---

## Demonstration Program

```mathscript
LET a = 10 + 20 * (5 - 2);
LET b = a ^ 2;
PRINT b;
```

**Expected Three-Address Code (TAC):**
```text
t1 = 5 - 2
t2 = 20 * t1
t3 = 10 + t2
a = t3
t4 = a ^ 2
b = t4
PRINT b
```

**Expected Output:** `4900`  
**Compilation Status:** `SUCCESS`
