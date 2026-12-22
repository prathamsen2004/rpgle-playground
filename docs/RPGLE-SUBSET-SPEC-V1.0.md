# RPGLE Playground
## RPGLE Subset Language Specification — V1.0

**Phase:** Phase 1 — Core Interpreter Engine
**Status:** Implementation verified — final Phase 1 Git closure pending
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

The listed declaration forms are implemented as custom interpreter grammar. Exact IBM RPGLE compatibility has not been established.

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

Procedures are implemented as a documented custom subset.

Verified capabilities:
- DCL-PROC / END-PROC procedure declarations.
- Optional DCL-PI / END-PI parameter interfaces.
- Interface name validation.
- Typed parameters and argument-count validation.
- Parameter type validation during binding.
- Procedure-local parameter scope.
- Procedure calls with arguments and nested procedure calls.
- RETURN with and without a value.
- Typed procedure return-value validation.
- Runtime recursion protection.

The implemented grammar requires semicolon-terminated declarations and statements. Procedure interfaces use parameter declarations with a name and data type. Procedure calls support comma-separated arguments. RETURN is valid only inside a procedure.

Nested procedure declarations are not supported. These are custom interpreter semantics; exact IBM RPGLE compatibility is not claimed.

## 8. Built-in functions and string operations

The interpreter implements a selected subset of built-in and string functions.

Built-in functions:
- `%LEN`
- `%TRIM`
- `%TRIML`
- `%TRIMR`
- `%UPPER`
- `%LOWER`
- `%SUBST`
- `%SCAN`
- `%REPLACE`
- `%CONCAT`

Custom string operations:
- CAT
- CHECK
- CHECKR
- SCAN

BIF arguments use colon-separated syntax in the implemented parser. Function-specific validation and runtime behaviour are covered by automated tests.

This is a selected subset. Support for every IBM RPGLE built-in function is not claimed.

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

The diagnostic framework provides four categories:
- LEXICAL
- SYNTAX
- TYPE
- RUNTIME

Diagnostics carry a human-readable message and source line/column information where available. ParseException compatibility is preserved through the existing diagnostic hierarchy.

Lexical errors include invalid characters, unterminated strings and missing built-in function names. Type validation errors are represented as TYPE diagnostics. Runtime errors remain distinct from type errors.

Source positions are not guaranteed for every runtime failure, particularly when the relevant expression does not retain a source token.

## 13. Testing and verification

Automated tests cover:
- Lexer tokenization, source positions and malformed input.
- Parser grammar, invalid syntax and AST construction.
- Data type declarations, validation and boundaries.
- Arithmetic, decimal operations and operator precedence.
- Logical operators and short-circuit evaluation.
- Nested conditional statements and loops.
- Procedure calls, parameters, local scope and RETURN behaviour.
- Runtime isolation, loop limits and recursion protection.
- Lexical, syntax, type and runtime diagnostics.

Latest verified complete Maven test execution:

| Metric | Result |
|---|---:|
| Total tests | 282 |
| Passed | 282 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |

Command: `mvn clean test`

Verification date: 22 December 2026.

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



## 16. Verified implementation status — 22 December 2026

This section records the implementation state verified by source inspection and automated tests. It supersedes earlier draft statements that describe implemented features as pending.

### Implemented and tested

- Free-format source handling and `**FREE` directive recognition.
- Source-format detection for FREE and FIXED; fixed-format execution is not implemented.
- Lexer identifiers, keywords, integer and decimal literals, strings, operators, comments and source positions.
- DCL-S declarations and INZ initialization.
- INT, CHAR, VARCHAR, PACKED and ZONED custom type descriptors.
- CHAR padding and VARCHAR variable-length behaviour.
- BigDecimal-based decimal arithmetic and declared precision/scale validation.
- Assignment and expression evaluation.
- DSPLY, IF / ELSE / ENDIF and DOW / ENDDO.
- Arithmetic, comparison and logical operators.
- Unary operators and parenthesized expressions.
- Procedure declarations, interfaces, parameter binding and validation.
- Procedure-local scope, nested procedure calls and RETURN semantics.
- Selected built-in functions and custom string operations.
- Runtime environment isolation, loop protection and recursion protection.
- Diagnostic categories LEXICAL, SYNTAX, TYPE and RUNTIME, with source locations where available.

### Important implementation limitations

- This is a custom RPGLE subset, not a complete IBM RPGLE implementation.
- Fixed-format RPGLE parsing and execution are not supported.
- INT(n), PACKED(p), PACKED(p:s), ZONED(p) and ZONED(p:s) are custom grammar forms. Exact IBM RPGLE compatibility has not been established.
- PACKED and ZONED use BigDecimal internally; physical IBM i storage encodings are not implemented.
- Decimal division uses Java DECIMAL128.
- Decimal assignments requiring rounding are rejected by the current runtime.
- Only the documented selection of BIFs and string operations is supported.
- Source locations are provided where available; not every runtime failure is guaranteed to have a source position.
- Passing custom interpreter tests does not establish equivalence with IBM i compilation or execution.

### Verification baseline

The complete Maven test suite passed on 22 December 2026:

- 282 tests run.
- 282 passed.
- 0 failures.
- 0 errors.
- 0 skipped.

Command: `mvn clean test`

### Phase 1 closure status

Implementation and feature verification tasks are complete. The V1.0 documentation has been updated and is awaiting final review. The final Git checkpoint and push remain pending.

The V1.0 specification documents the implemented custom subset and its known limitations. Git submission is required before declaring Phase 1 formally closed.
