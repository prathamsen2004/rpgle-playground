# RPGLE Playground
## RPGLE Subset Language Specification — V1.0

**Phase:** Phase 1 — Core Interpreter Engine
**Status:** Draft — scope confirmed, technical details pending validation
**Implementation language:** Java 21

---

## 1. Objective

Build a reliable custom interpreter for a documented subset of free-format RPGLE. The interpreter must tokenize source code, parse it into an AST, execute supported statements, validate data types and provide source-aware diagnostics. It does not claim complete IBM RPGLE compiler compatibility.

## 2. Confirmed source format

- Free-format RPGLE only for V1.0.
- Support the `**FREE` directive.
- Case-insensitive keywords and identifiers.
- Accurate source line and column tracking.
- Fixed-format parsing is deferred.

## 3. Data types

Target types:
- INT — integer values.
- CHAR(n) — fixed-length character data.
- VARCHAR(n) — variable-length character data.
- PACKED(p:s) — packed decimal.
- ZONED(p:s) — zoned decimal, subject to scope validation.

Requirements: validate length, precision, scale, overflow and assignment compatibility; implement appropriate defaults; use BigDecimal for decimal arithmetic; test string length and padding.

Exact RPGLE declaration syntax and semantics must be verified before implementation.

## 4. Variable declarations and initialization

Target capabilities:
- DCL-S declarations.
- Supported data types and attributes.
- Optional initialization and default values.
- Duplicate declaration detection.
- Type and length validation.

Illustrative target syntax:

```rpgle
**FREE
DCL-S AGE INT(10) INZ(25);
DCL-S NAME CHAR(30) INZ('Pratham');
DCL-S CITY VARCHAR(50);
DCL-S PRICE PACKED(9:2) INZ(99.50);
```

These are proposed examples, not a claim that the current interpreter supports them. Validate exact compatibility before freezing the grammar.

## 5. Expressions and operators

Arithmetic: `+`, `-`, `*`, `/`

Comparison: `=`, `<>`, `>`, `<`, `>=`, `<=`

Logical: `AND`, `OR`, `NOT`

Requirements:
- Correct operator precedence.
- Parenthesized expressions and unary operators.
- Numeric and string comparisons.
- Type validation.
- Division-by-zero protection.

## 6. Statements and control flow

Target statements:
- DCL-S
- Assignment
- DSPLY
- IF / ELSE / ENDIF
- DOW / ENDDO

Include nested conditions and loops, correct execution order and safe loop limits.

## 7. Procedures and parameters

Procedures are included in Phase 1.

Target capabilities:
- Procedure declarations and interfaces.
- Parameters and argument validation.
- Return values.
- Local variable scope.
- Procedure calls and nested procedure calls.
- Recursion limits.

The procedure grammar and exact RPGLE-compatible syntax must be verified before implementation. Do not assume proposed keywords or syntax are supported until validated.

## 8. Built-in functions

Implement a documented selection of RPGLE built-in functions with function-specific argument validation, correct return types, boundary tests and clear unsupported-function diagnostics. Do not claim support for every IBM RPGLE BIF.

## 9. Lexer requirements

Support identifiers, keywords, integer and decimal literals, single-quoted strings, arithmetic and comparison operators, logical operators, parentheses, separators, comments, doubled quote handling, accurate source positions and invalid-character detection.

## 10. Parser requirements

Support the agreed grammar for declarations and initialization, assignments, expressions, display statements, conditional statements, loops, procedures and calls, and selected built-in functions. Malformed and incomplete statements must produce useful syntax diagnostics.

## 11. Runtime requirements

- Isolated execution environments.
- Type-safe variable operations.
- Deterministic expression evaluation.
- Decimal precision handling.
- Procedure-local scope.
- Parameter and return-value validation.
- Recursion and loop iteration limits.
- Output isolation and safe failure handling.

## 12. Diagnostic framework

Provide consistent diagnostics for lexical, syntax, type and runtime errors. Each diagnostic should include an error category, human-readable message, line number, column number and relevant source location where available. Preserve existing ParseException compatibility where practical.

## 13. Testing requirements

Test lexer tokenization and malformed input, parser grammar and invalid syntax, AST construction, data type defaults and boundaries, decimal precision and overflow, assignment compatibility, expression precedence, logical operators, nested control flow, procedure calls and parameters, local scope and recursion limits, runtime isolation, loop protection and source-aware diagnostics.

Preserve existing passing tests unless a deliberate specification change requires updating them.

## 14. Phase 1 completion criteria

Phase 1 is complete only when:
1. All agreed language features are implemented.
2. Every supported feature has automated tests.
3. Boundary and malformed-input cases are covered.
4. Runtime isolation and execution protections are verified.
5. Diagnostics are consistent.
6. Documentation accurately describes supported syntax and limitations.
7. The complete Maven test suite passes.
8. A clean Git checkpoint is committed and pushed.

## 15. Compatibility policy

RPGLE Playground is a custom interpreter for a documented RPGLE subset. A feature may be called supported only when its syntax, parser implementation, runtime behaviour and automated tests are verified. Passing custom interpreter tests does not establish equivalence with IBM i compilation or execution.

---

**Next milestone:** Validate and freeze the detailed V1.0 grammar before implementation changes.

## 16. Verified implementation status — 18 December 2026

This section records the current implementation state. It supersedes any earlier wording that could imply a planned feature is already implemented.

### Implemented and covered by automated tests

- Free-format source handling and source-format detection.
- Lexer support for identifiers, keywords, integer and decimal literals, strings, operators, comments and source positions.
- DCL-S declarations and INZ initialization.
- INT, CHAR, VARCHAR, PACKED and ZONED custom type descriptors.
- CHAR trailing-space padding and VARCHAR variable-length behaviour.
- BigDecimal-based decimal arithmetic and declared precision/scale validation.
- Assignment, DSPLY, IF/ELSE/ENDIF and DOW/ENDDO.
- Arithmetic operators: +, -, *, /.
- Comparison operators: =, <>, >, <, >=, <=.
- Unary + and -.
- Parenthesized expressions and operator precedence.
- Isolated runtime environments.

### Not implemented yet

- Logical AND, OR and NOT.
- Procedure declarations, parameters, calls and return values.
- Procedure-local scope and recursion.
- Built-in functions (BIFs).
- Function-call expressions.
- Consistent source-aware runtime diagnostics.

### Important implementation limitations

- INT(n), PACKED(p), PACKED(p:s), ZONED(p) and ZONED(p:s) are current custom grammar forms; exact IBM RPGLE compatibility has not been established.
- PACKED and ZONED are represented internally using BigDecimal. Their physical storage encodings are not implemented.
- Decimal division currently uses Java DECIMAL128.
- Decimal assignments requiring rounding are rejected by the current runtime.
- These behaviours are interpreter design decisions until verified against IBM RPGLE documentation and behaviour.

### Verification baseline

The last recorded complete Maven test run passed 160 tests with zero failures, errors or skipped tests on 18 December 2026. A fresh test run is required after subsequent code or specification changes.

**Status remains Draft. Phase 1 is not complete.**