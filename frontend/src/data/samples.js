export const SAMPLE_PROGRAMS = [
  {
    id: 'final-demo',
    label: 'Demo: Final Showcase (4900)',
    description: 'Combined precedence, variables, exponentiation, and TAC demo.',
    expected: '4900',
    code: `LET a = 10 + 20 * (5 - 2);
LET b = a ^ 2;
PRINT b;`
  },
  {
    id: 'basic-arithmetic',
    label: 'Example 1: Basic Arithmetic',
    description: 'Parentheses override multiplication precedence.',
    expected: '70',
    code: `LET a = 10 + 20 * (5 - 2);
PRINT a;`
  },
  {
    id: 'variables',
    label: 'Example 2: Variables',
    description: 'Declare and reuse variables inside arithmetic expressions.',
    expected: '70',
    code: `LET x = 10;
LET y = 5;
LET z = x * y + 20;
PRINT z;`
  },
  {
    id: 'exponentiation',
    label: 'Example 3: Exponentiation',
    description: 'Right-associative power evaluation: 2 ^ (3 ^ 2).',
    expected: '512',
    code: `LET a = 2 ^ 3 ^ 2;
PRINT a;`
  },
  {
    id: 'unary-operators',
    label: 'Example 4: Unary Operators',
    description: 'Shows -2^2 = -(2^2) = -4 vs (-2)^2 = 4.',
    expected: '-4, 4',
    code: `LET a = -2^2;
LET b = (-2)^2;
PRINT a;
PRINT b;`
  },
  {
    id: 'decimals',
    label: 'Example 5: Decimal Arithmetic',
    description: 'Floating-point division and arithmetic.',
    expected: '4.2',
    code: `LET a = 10.5;
LET b = 2.5;
PRINT a / b;`
  },
  {
    id: 'error-syntax',
    label: 'Error Demo: Syntax Error',
    description: 'Triggers parser error for missing operand / unbalanced parens.',
    expected: 'SYNTAX ERROR',
    code: `LET a = (10 + 20;
PRINT a;`
  },
  {
    id: 'error-semantic',
    label: 'Error Demo: Semantic Error',
    description: 'Triggers semantic error for division by zero & undefined variable.',
    expected: 'SEMANTIC ERROR',
    code: `LET x = 5 - 5;
PRINT 10 / x;`
  },
  {
    id: 'error-lexical',
    label: 'Error Demo: Lexical Error',
    description: 'Triggers ANTLR lexer error for invalid character @.',
    expected: 'LEXICAL ERROR',
    code: `LET a = 10 @ 5;
PRINT a;`
  }
];

export const SYNTAX_REFERENCE = [
  { construct: 'Declaration', syntax: 'LET x = expr;' },
  { construct: 'Assignment', syntax: 'x = expr;' },
  { construct: 'Print', syntax: 'PRINT expr;' },
  { construct: 'Precedence 1 (High)', syntax: '( expr )' },
  { construct: 'Precedence 2 (Right)', syntax: 'a ^ b' },
  { construct: 'Precedence 3 (Unary)', syntax: '+a   -a' },
  { construct: 'Precedence 4 (Left)', syntax: '*   /   %' },
  { construct: 'Precedence 5 (Low)', syntax: '+   -' }
];
