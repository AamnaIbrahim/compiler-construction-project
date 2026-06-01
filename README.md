# Compiler Construction Project

It is a Java-based compiler front-end with a Swing GUI that processes a custom language through four classic compiler phases: Lexical Analysis, Syntax Analysis, Semantic Analysis, and Intermediate Code Generation.


## Language Supported

The compiler processes a simplified C-like language with the following constructs:

**Data Types:** `int`, `char`, `string`

**Keywords:** `if`, `else`, `do`, `while`

**Operators:** `+`, `-`, `*`, `/`, `=`, `<`, `>`, `<=`, `>=`, `==`

**Delimiters:** `;`, `(`, `)`, `{`, `}`

**Comments:**
- Single-line: `// ...`
- Multi-line: `/* ... */`

**Statements supported:**
- Variable declarations: `int x;`
- Assignments: `x = a + b * (a + 2);`
- Arithmetic expressions ending with `;`

---

## How to Run

### Requirements
- Java JDK 8 or higher
- No external libraries required

### Compile
```bash
javac *.java
```

### Run
```bash
java Main
```

The GUI window will open automatically.

---

## GUI Usage

The main window has two panels:

**INPUT CODE** — Paste or load source code here.

**OUTPUT RESULT** — Displays the output of whichever analysis phase you run.

### Buttons

| Button | Action |
|---|---|
| **Load File** | Opens a file chooser to load a `.txt` source code file |
| **Lexical Analyzer** | Runs tokenization and displays the Token Table, Symbol Table, and any Lexical Errors |
| **Syntax Analyzer** | Runs the SLR(1) parser and reports whether syntax is valid or shows the error location |
| **Semantic Analyzer** | Checks for undeclared variables and duplicate declarations |
| **Generate ICG** | Generates Three Address Code (TAC) for arithmetic expressions |
| **Exit** | Closes the application |

---

## Phase Details

### 1. Lexical Analyzer (`LexicalAnalyzer.java`)

Implemented as a hand-written Deterministic Finite Automaton (DFA) using a large `switch`-based state machine.

**Produces:**
- **Token list** — every lexeme with its token name, attribute value, and line number
- **Symbol table** — pre-loaded with 7 reserved keywords (`int`, `char`, `string`, `if`, `else`, `do`, `while`), extended with user-defined identifiers, integer values, and string literals
- **Errors list** — reports invalid lexemes, invalid identifiers, and unclosed multi-line comments with their line numbers

**Token types recognized:**

| Token Name | Example |
|---|---|
| `INT` | `int` |
| `CHAR` | `char` |
| `STRING` | `string` |
| `IF`, `ELSE`, `DO`, `WHILE` | keywords |
| `ID` | `total`, `x` |
| `IV` | `15`, `5` |
| `SL` | `"hello"` |
| Operators/Delimiters | `+`, `-`, `*`, `/`, `=`, `;`, `(`, `)`, etc. |

---

### 2. Syntax Analyzer (`SyntaxAnalyzer.java`)

Breaks source code into individual statements on `;` and validates each one.

**Grammar rules supported:**

```
E -> E + T | T
T -> T * F | F
F -> ( E ) | id
```

**Statement forms recognized:**
- Variable declaration: `TYPE ID ;`  (e.g. `int x;`)
- Assignment: `ID = Expression ;`  (e.g. `a = b + 5;`)
- Standalone expression: `Expression ;`

**Method:** SLR(1) parsing using a hard-coded parse table (12 states × 9 columns). Integer values (`IV`) are treated as identifiers (`ID`) during parsing so expressions like `b + 5` are accepted.

**Output:**
- Shows Token Table and Symbol Table
- Prints `Syntax Analysis Passed!` or an error message pinpointing the offending token

---

### 3. Semantic Analyzer (`SemanticAnalyzer.java`)

Performs two checks by scanning the token list linearly:

1. **Duplicate declaration** — if a variable is declared with `int`/`char`/`string` and a matching name already exists in the declared variables map, an error is reported.
2. **Undeclared variable usage** — if a token with type `ID` is encountered and its name is not in the declared variables map (and it is not immediately preceded by a type keyword), an undeclared variable error is reported.

**Output:** Either `Semantic Analysis Passed!` or a list of semantic errors with line numbers.

---

### 4. Intermediate Code Generator (`IntermediateCodeGen.java`)

Generates Three Address Code (TAC) for arithmetic expressions.

**Algorithm:**
1. Collects expression tokens (`ID`, `IV`, `+`, `-`, `*`, `/`, `(`, `)`) statement by statement (split on `;`)
2. Converts each expression to postfix using the **Shunting-Yard algorithm** (respects `*`/`/` over `+`/`-` precedence)
3. Evaluates the postfix using a value stack to emit TAC instructions using generated temporaries `t1`, `t2`, ...

**Example — input:**
```
total = a + b * ( a + 2 );
```
**TAC output:**
```
t1 = a + 2
t2 = b * t1
t3 = a + t2
```

---

## Test Files

### test1\_valid\_code.txt — Expected: all phases pass
```
int a;
int b;
int total;
a = 15;
b = 5;
total = a + b * ( a + 2 );
```

### test2\_lexical\_error.txt — Expected: lexical errors reported
```
int a;
int b;
a = 5 @ 3;          // invalid character '@'
/* this comment
is not closed       // unclosed multi-line comment
```

### test3\_syntax\_error.txt — Expected: syntax error reported
```
total = a + * b;    // '+' followed directly by '*' is invalid
```

### test4\_semantic\_error.txt — Expected: semantic errors reported
```
int a;
int a;              // duplicate declaration
a = x + 5;         // 'x' is undeclared
```

---

## Known Limitations

- Semantic analyzer uses a single flat scope; no block-level (`{}`) scoping is implemented.
- The SLR grammar covers arithmetic expressions only; `if`/`else`/`while` blocks are not parsed structurally.
- ICG does not handle assignment targets; only the right-hand-side expression is broken into TAC.
- String literals in expressions are not supported by the SLR parser or ICG.
- The `char` and `string` type keyword tokens are not currently mapped in the SLR table, so declarations of those types pass only through the declaration shortcut check (`TYPE ID ;`), not through expression parsing.