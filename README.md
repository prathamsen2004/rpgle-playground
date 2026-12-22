# RPGLE Playground

**A Browser-Based RPGLE Learning and Execution Environment**

RPGLE Playground is a developer-focused project designed to make RPGLE
programming more accessible through a modern browser-based development
environment.

The project aims to provide an integrated code editor, a custom RPGLE
interpreter, real-time program execution, output management, and
meaningful error diagnostics.

Development is organized into three phases: the Core Interpreter Engine,
Backend Execution Platform, and Browser-Based Frontend.

> **Current development status:** Phase 1 --- Core Interpreter Engine is in final closure. The procedure declaration and parameter-passing milestone
> has been implemented and committed. The Java-based interpreter
> supports a tested subset of RPGLE free-format syntax; it is not a full
> IBM i compiler replacement.

------------------------------------------------------------------------

## 1. Project Vision

Build a modern, reliable, and extensible RPGLE development environment
that simplifies RPGLE learning and experimentation.

### Key Objectives

-   Provide an accessible environment for writing and executing RPGLE
    programs.
-   Implement a structured Java-based RPGLE interpreter.
-   Support a clearly documented subset of RPGLE syntax and semantics.
-   Provide meaningful syntax and runtime diagnostics.
-   Deliver a modern IDE-like browser experience.
-   Design the architecture to support future language features and
    execution capabilities.

------------------------------------------------------------------------

## 2. Project Development Roadmap

The project is divided into three major development phases.

### Phase 1 --- Core Interpreter Engine

**Objective:** Build the foundational RPGLE interpreter capable of
analyzing and executing supported RPGLE programs.

#### 1.1 Language Processing Foundation

-   [x] Source code ingestion and processing.
-   [x] Source format detection foundation.
-   [x] Lexer and token generation.
-   [x] Token position and location tracking.
-   [x] Parser and syntax validation.
-   [x] Abstract Syntax Tree (AST) construction.

#### 1.2 Language Features

-   [x] Variable declarations using DCL-S.
-   [x] Basic data type descriptors.
-   [x] INT, CHAR, VARCHAR, PACKED, and ZONED subset.
-   [x] Variable initialization using INZ.
-   [x] Variable assignment.
-   [x] Integer and decimal literals.
-   [x] Arithmetic expressions and operator precedence.
-   [x] Comparison operators: =, \<\>, \>, \<, \>=, \<=.
-   [x] Unary positive and negative operators.
-   [x] Parenthesized expressions.
-   [x] DSPLY statements.
-   [x] IF / ELSE / ENDIF.
-   [x] DOW / ENDDO.
-   [x] Logical operators: AND, OR, NOT.
-   [x] Procedure declarations and subprocedure calls (supported
    subset).
-   [x] Procedure parameter interfaces and argument passing (DCL-PI
    subset).
-   [x] Procedure return values and RETURN semantics (verified subset).
-   [x] Selected Built-in Functions (BIFs).
-   [x] Selected RPGLE string operations.

#### 1.3 Runtime Execution Engine

-   [x] Variable environment and symbol management.
-   [x] Expression evaluation.
-   [x] Statement execution.
-   [x] Conditional execution.
-   [x] Loop execution.
-   [x] Runtime error handling foundation.
-   [x] Execution isolation between interpreter instances.
-   [x] Loop iteration protection.
-   [x] Output capture and management.
-   [x] Structured diagnostic framework with source locations where available.
-   [x] Procedure-local parameter scope and nested procedure calls.
-   [x] Recursion protection and validation.

#### 1.4 RPGLE Source Format Support

-   [x] Free-format source handling foundation.
-   [x] Source format detection.
-   [ ] Expanded free-format compatibility.
-   [ ] Fixed-format RPGLE.
-   [ ] Format-specific parsing rules.

**Initial compatibility scope:** Free-format RPGLE. Fixed-format support
is deferred.

#### 1.5 Diagnostics and Quality

-   [x] Lexer error position tracking.
-   [x] Parser error reporting with line and column information.
-   [x] Runtime error handling foundation.
-   [x] Unit and integration tests for implemented features.
-   [ ] Consistent runtime diagnostic structure.
-   [ ] Broader realistic RPGLE program test cases.
-   [ ] Final Phase 1 compatibility validation.

### Phase 1 Completion Criteria

-   Supported RPGLE syntax and semantics are documented.
-   Lexer, parser, AST, and runtime are integrated.
-   Agreed Phase 1 language features are implemented.
-   Core language features pass automated tests.
-   Runtime errors are reported consistently.
-   End-to-end execution tests pass.

------------------------------------------------------------------------

### Phase 2 --- Backend and Execution Platform

**Status: Planned**

**Objective:** Convert the interpreter into a structured backend
execution service.

#### 2.1 Backend Foundation

-   Java 21 backend.
-   Spring Boot application.
-   Modular service architecture.
-   Interpreter integration.
-   Centralized configuration and exception handling.

#### 2.2 REST API Development

-   Program execution API.
-   Source validation API.
-   Syntax and runtime diagnostics API.
-   Execution output API.
-   Source format selection.
-   Example program retrieval.

#### 2.3 Execution Management

-   Request-based program execution.
-   Standard input and output handling.
-   Execution status and response management.
-   Execution time limits.
-   Resource consumption limits.
-   Controlled execution lifecycle.

#### 2.4 Security and Reliability

-   Input validation.
-   Safe execution boundaries.
-   Protection against uncontrolled execution.
-   Request size limits.
-   Appropriate isolation and resource controls.
-   Consistent API error responses.

#### 2.5 API Documentation and Testing

-   OpenAPI / Swagger documentation.
-   Controller and service tests.
-   Integration tests.
-   API validation.
-   Error handling verification.

### Phase 2 Completion Criteria

-   Backend APIs are operational.
-   Interpreter execution is accessible through REST endpoints.
-   Input, output, and diagnostics are correctly returned.
-   Execution limits and safety controls are implemented.
-   APIs are documented and integration-tested.

------------------------------------------------------------------------

### Phase 3 --- Frontend and Product Experience

**Status: Planned**

**Objective:** Build a polished browser-based RPGLE Playground.

#### 3.1 Frontend Foundation

-   React application.
-   TypeScript integration.
-   Tailwind CSS.
-   Responsive application layout.
-   Reusable UI components.

#### 3.2 Code Editor

-   Monaco Editor integration.
-   RPGLE syntax highlighting.
-   Code editing and formatting experience.
-   Line numbering.
-   Editor themes.
-   Source format selection.
-   Basic code navigation.

#### 3.3 Execution Interface

-   Run program functionality.
-   Stop execution functionality.
-   Backend API integration.
-   Standard input panel.
-   Execution output console.
-   Error and diagnostic panel.
-   Execution status indicators.

#### 3.4 Learning Experience

-   Example RPGLE programs.
-   Ready-to-run code samples.
-   Beginner-friendly learning tutorials.
-   Language feature references.
-   Helpful error messages.

#### 3.5 Program Management

-   Program file explorer.
-   Create and manage program files.
-   Save and load programs.
-   Program organization.
-   Execution history, if required.

#### 3.6 Product Quality

-   Responsive UI.
-   Consistent design system.
-   Loading and error states.
-   Frontend testing.
-   End-to-end testing.
-   Deployment and release preparation.

------------------------------------------------------------------------

## 3. Technology Stack

  **Layer**                     **Technology**
  ----------------------------- -------------------------
  Programming Language          Java 21
  Interpreter                   Custom Java Interpreter
  Build Tool                    Apache Maven
  Testing                       JUnit 5
  Numeric Representation        BigDecimal
  Version Control               Git + GitHub
  Backend (Planned)             Spring Boot
  API Architecture (Planned)    REST
  API Documentation (Planned)   OpenAPI / Swagger
  Frontend (Planned)            React + TypeScript
  Code Editor (Planned)         Monaco Editor
  Styling (Planned)             Tailwind CSS

------------------------------------------------------------------------

## 4. High-Level System Architecture

                        USER
                         |
                         v
              +------------------------+
              |     React Frontend     |
              |                        |
              |   Monaco Code Editor   |
              |   Input / Output       |
              |   Diagnostics          |
              +------------------------+
                         |
                         v
              +------------------------+
              |   Spring Boot Backend  |
              |                        |
              |   REST API             |
              |   Request Validation   |
              |   Execution Management |
              +------------------------+
                         |
                         v
              +------------------------+
              |   RPGLE Interpreter    |
              |                        |
              |   Source Processing   |
              |   Lexer                |
              |   Parser               |
              |   AST                  |
              |   Runtime Environment  |
              |   Execution Engine     |
              +------------------------+
                         |
                         v
              +------------------------+
              |    Execution Result    |
              |                        |
              |   Program Output       |
              |   Diagnostics          |
              |   Execution Status     |
              +------------------------+

The architecture separates language processing, program execution,
backend APIs, and frontend presentation to support maintainability and
future extensibility.

*Note: The backend and frontend are planned components and are not yet
implemented.*

------------------------------------------------------------------------

## 5. Current Implementation Status

**Last updated: 22 December 2026**

### 5.1 Completed and Verified

  **Component**                             **Current Status**
  ----------------------------------------- ----------------------
  Java 21 + Maven setup                     Implemented
  Source format detection foundation        Implemented
  Free-format source handling               Implemented
  Lexer and token generation                Implemented
  Token position tracking                   Implemented
  AST foundation                            Implemented
  Arithmetic expression parsing             Implemented
  Comparison operators                      Implemented
  Unary operators                           Implemented
  Parenthesized expressions                 Implemented
  DCL-S variable declarations               Implemented
  Data type descriptors                     Implemented
  INT data type subset                      Implemented
  CHAR and VARCHAR subset                   Implemented
  PACKED and ZONED subset                   Implemented
  INZ initialization                        Implemented
  BigDecimal arithmetic                     Implemented
  Variable assignment and validation        Implemented
  DSPLY statements                          Implemented
  IF / ELSE statements                      Implemented
  DOW loops                                 Implemented
  Logical operators (AND / OR / NOT)        Implemented
  Procedure declarations and calls          Implemented (subset)
  DCL-PI parameter interfaces               Implemented (subset)
  Runtime argument binding and validation   Implemented
  Procedure-local parameter scope           Implemented
  Nested procedure calls                    Implemented
  Procedure RETURN semantics                 Implemented (subset)
  Selected Built-in Functions (BIFs)         Implemented (subset)
  Custom string operations                   Implemented (subset)
  Structured diagnostic categories           Implemented
  Recursion protection                       Implemented
  Runtime environment                       Implemented
  Interpreter execution engine              Implemented
  Execution environment isolation           Implemented
  Loop iteration protection                 Implemented
  Basic runtime error handling              Implemented

### 5.2 Pending Development

- Expanded RPGLE language compatibility beyond the documented custom subset.
- Fixed-format RPGLE parsing and execution.
- Broader compatibility testing against IBM i compiler behaviour.
- Final Phase 1 Git checkpoint and submission.
### 5.3 Important Implementation Notes

- The interpreter supports a custom, documented subset of RPGLE free-format syntax.
- Fixed-format parsing and execution are deferred.
- Decimal arithmetic uses Java BigDecimal.
- PACKED and ZONED use BigDecimal internally; physical IBM i storage encoding is not implemented.
- Decimal division currently uses DECIMAL128.
- Some declaration and assignment rules are custom interpreter policies. Exact IBM RPGLE compatibility has not been established.
- Full IBM i compiler compatibility is not claimed.
- Procedure support includes DCL-PROC / END-PROC, optional DCL-PI / END-PI, parameter binding and validation, local scope, nested calls, and RETURN semantics.
- Recursion and loop execution are protected by runtime limits.
- Selected BIFs include %LEN, %TRIM, %TRIML, %TRIMR, %UPPER, %LOWER, %SUBST, %SCAN, %REPLACE and %CONCAT.
- Custom string operations include CAT, CHECK, CHECKR and SCAN.
- Diagnostics distinguish LEXICAL, SYNTAX, TYPE and RUNTIME categories. Source locations are included where available.
- Source-format detection can identify FREE and FIXED formats; this does not mean fixed-format execution is supported.
- The interpreter is a learning and experimentation project, not an IBM i compiler replacement.
### 5.4 Automated Testing

**Latest verified Maven clean test execution: 22 December 2026**

| Metric | Result |
|---|---:|
| Total tests | 282 |
| Passed | 282 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |

All 282 automated tests passed in the latest verified `mvn clean test` execution on 22 December 2026.
------------------------------------------------------------------------

## 6. Repository Structure

    rpgle-playground/
    |
    ├── docs/
    │   └── RPGLE-SUBSET-SPEC-V1.0.md
    |
    ├── interpreter/
    │   └── rpgle-interpreter/
    │       ├── src/
    │       │   ├── main/
    │       │   │   └── java/com/rpgle/
    │       │   │       ├── lexer/
    │       │   │       ├── parser/
    │       │   │       ├── ast/
    │       │   │       ├── runtime/
    │       │   │       ├── errors/
    │       │   │       └── token/
    │       │   │
    │       │   └── test/
    │       │       └── java/com/rpgle/
    │       │
    │       └── pom.xml
    |
    ├── backend/                 # Planned - Phase 2
    |
    ├── frontend/                # Planned - Phase 3
    |
    └── README.md

------------------------------------------------------------------------

## 7. Getting Started

### Prerequisites

-   Java 21
-   Apache Maven 3.9+
-   Git

### Clone Repository

    git clone https://github.com/prathamsen2004/rpgle-playground.git
    cd rpgle-playground

### Build Interpreter

    cd interpreter/rpgle-interpreter
    mvn clean package

### Run Automated Tests

    mvn clean test

------------------------------------------------------------------------

## 8. Development Principles

The project follows these engineering principles:

-   Modular and maintainable architecture.
-   Clear separation of concerns.
-   Test-driven verification of core functionality.
-   Explicitly documented language compatibility.
-   Consistent error handling and diagnostics.
-   Secure execution boundaries.
-   Incremental feature development.
-   Version-controlled implementation milestones.

------------------------------------------------------------------------

## 9. Future Enhancements

Potential future improvements include:

-   Expanded RPGLE language compatibility.
-   More advanced RPGLE data structures and operations.
-   IBM i integration through an authorized compiler or execution
    environment, if available.
-   Advanced debugging capabilities.
-   Step-by-step execution.
-   Variable inspection.
-   Execution history and saved programs.
-   Interactive learning exercises.
-   Additional language documentation and tutorials.

These enhancements are exploratory and are not part of the currently
completed implementation.

------------------------------------------------------------------------

## 10. Development Roadmap Summary

  -------------------------------------------------------------------------------
  **Phase**     **Focus**                                  **Status**
  ------------- ------------------------------------------ ----------------------
  Phase 1       Core Interpreter Engine                    Final closure pending Git submission

  Phase 2       Backend & Execution Platform               Planned

  Phase 3       Frontend & Product Experience              Planned
  -------------------------------------------------------------------------------

**Development Strategy:** Complete and validate the core interpreter
before building the backend execution platform, and complete the backend
before beginning frontend integration.

------------------------------------------------------------------------

## Project Goal

The ultimate goal of RPGLE Playground is to make RPGLE programming more
accessible through a modern development experience while building a
technically sound, extensible, and reliable execution platform.

**Built with Java. Designed for learning. Engineered for
extensibility.**
