grammar MathScript;

/*
 * MathScript Combined Grammar (ANTLR 4.13.2)
 *
 * Operator precedence (highest to lowest):
 *   1. Parentheses:    ( expr )
 *   2. Exponentiation: ^           (right-associative; binds tighter than unary)
 *   3. Unary:          + , -       (prefix)
 *   4. Multiplicative: * , / , %   (left-associative)
 *   5. Additive:       + , -       (left-associative)
 *
 * Key examples:
 *   2 ^ 3 ^ 2   ->  2 ^ (3 ^ 2)  =  512
 *   -2 ^ 2      ->  -(2 ^ 2)     =  -4
 *   (-2) ^ 2    ->  (-2) ^ 2     =  4
 *   10 + 20 * 5 ->  10 + (20*5)  =  110
 *   (10+20) * 5 ->  (10+20) * 5  =  150
 */

// ==================== PARSER RULES ====================

program
    : statement+ EOF
    ;

statement
    : declarationStatement
    | assignmentStatement
    | printStatement
    ;

declarationStatement
    : LET IDENTIFIER ASSIGN expression SEMICOLON
    ;

assignmentStatement
    : IDENTIFIER ASSIGN expression SEMICOLON
    ;

printStatement
    : PRINT expression SEMICOLON
    ;

expression
    : additiveExpr
    ;

// Lowest precedence: addition and subtraction (left-associative)
additiveExpr
    : multiplicativeExpr ((PLUS | MINUS) multiplicativeExpr)*
    ;

// Multiplication, division, and modulus (left-associative)
multiplicativeExpr
    : unaryExpr ((MUL | DIV | MOD) unaryExpr)*
    ;

// Unary prefix + and - (lower precedence than ^ so -2^2 == -(2^2) == -4)
unaryExpr
    : op=(PLUS | MINUS) unaryExpr   # UnaryOpExpr
    | powerExpr                     # PowerDelegateExpr
    ;

// Highest binary precedence: exponentiation (right-associative)
// Right operand is unaryExpr so both 2^3^2 -> 2^(3^2) and 2^-3 -> 2^(-3) work.
powerExpr
    : primaryExpr (POW unaryExpr)?
    ;

// Parentheses, numbers, and variable references
primaryExpr
    : LPAREN expression RPAREN      # ParenExpr
    | NUMBER                        # NumberExpr
    | IDENTIFIER                    # VariableExpr
    ;

// ==================== LEXER RULES ====================

LET         : 'LET' ;
PRINT       : 'PRINT' ;

ASSIGN      : '=' ;
PLUS        : '+' ;
MINUS       : '-' ;
MUL         : '*' ;
DIV         : '/' ;
MOD         : '%' ;
POW         : '^' ;
LPAREN      : '(' ;
RPAREN      : ')' ;
SEMICOLON   : ';' ;

NUMBER
    : DIGIT+ ('.' DIGIT+)?
    ;

IDENTIFIER
    : [a-zA-Z_] [a-zA-Z0-9_]*
    ;

fragment DIGIT
    : [0-9]
    ;

// Skip spaces, tabs, carriage returns, and newlines
WS
    : [ \t\r\n]+ -> skip
    ;
