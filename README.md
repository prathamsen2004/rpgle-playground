# RPGLE Playground

**A Browser-Based RPGLE Learning and Execution Environment**

RPGLE Playground is a developer-focused platform designed to help learners and developers write, understand, and execute RPGLE programs through a modern browser-based development environment.

The project aims to provide an accessible RPGLE programming experience with an integrated code editor, execution engine, real-time output, and meaningful error diagnostics.

The platform is being developed in three structured phases, beginning with the core interpreter engine, followed by the backend execution platform and finally the browser-based user interface.

---

## 1. Project Vision

Build a modern, reliable, and extensible RPGLE development environment that simplifies RPGLE learning and experimentation.

### Key Objectives

- Provide an accessible environment for writing and executing RPGLE programs.
- Implement a structured RPGLE interpreter with a clearly defined language subset.
- Support RPGLE free-format and fixed-format source code.
- Provide meaningful syntax and runtime error diagnostics.
- Deliver a modern IDE-like browser experience.
- Design the architecture to support future language features and execution capabilities.

> **Important:** The initial execution engine is a custom Java-based interpreter. It does not currently provide full IBM i compiler compatibility. Language compatibility will be expanded incrementally and documented explicitly.

---

## 2. Project Development Roadmap

The project is divided into three major development phases.

### Phase 1 — Core Interpreter Engine

**Objective:** Build the foundational RPGLE interpreter capable of analyzing and executing supported RPGLE source programs.

#### 1.1 Language Processing Foundation
- Source code ingestion and processing.
- Source format detection.
- Lexer and token generation.
- Token position and location tracking.
- Parser and syntax validation.
- Abstract Syntax Tree (AST) construction.

#### 1.2 Language Features
- Variable declarations.
- Supported data types.
- Variable assignment.
- Arithmetic expressions and operator precedence.
- Comparison operators.
- Logical operators.
- Conditional statements (IF / ELSE).
- Looping constructs (DOW and additional supported loop types).
- String operations and expressions.
- Built-in Functions (BIFs).
- Procedures and subprocedures.

#### 1.3 Runtime Execution Engine
- Variable environment and symbol management.
- Expression evaluation.
- Statement execution.
- Conditional execution.
- Loop execution.
- Runtime error handling.
- Execution safety and iteration limits.
- Output capture and management.

#### 1.4 RPGLE Source Format Support
- Free-format RPGLE.
- Fixed-format RPGLE.
- Source format detection and validation.
- Format-specific parsing rules.

#### 1.5 Diagnostics and Quality
- Syntax error reporting.
- Runtime error reporting.
- Line and column information.
- Consistent diagnostic structure.
- Unit and integration testing.
- Realistic RPGLE program test cases.

**Phase 1 Completion Criteria**
- The supported RPGLE language subset is documented.
- Lexer, parser, AST, and runtime are integrated.
- Free-format and fixed-format handling is implemented for the declared scope.
- Core language features pass automated tests.
- Runtime errors are reported consistently.
- End-to-end execution tests pass.

---

### Phase 2 — Backend and Execution Platform

**Objective:** Convert the interpreter into a structured backend execution service that can be consumed by the frontend.

#### 2.1 Backend Foundation
- Java 21 backend.
- Spring Boot application.
- Modular service architecture.
- Interpreter integration.
- Centralized configuration and exception handling.

#### 2.2 REST API Development
- Program execution API.
- Source validation API.
- Syntax and runtime diagnostics API.
- Execution output API.
- Source format selection.
- Example program retrieval.

#### 2.3 Execution Management
- Request-based program execution.
- Standard input and output handling.
- Execution status and response management.
- Execution time limits.
- Resource consumption limits.
- Controlled execution lifecycle.

#### 2.4 Security and Reliability
- Input validation.
- Safe execution boundaries.
- Protection against uncontrolled execution.
- Request size limits.
- Appropriate isolation and resource controls.
- Consistent API error responses.

#### 2.5 API Documentation and Testing
- REST API documentation using OpenAPI/Swagger.
- Controller and service tests.
- Integration tests.
- API validation.
- Error handling verification.

**Phase 2 Completion Criteria**
- Backend APIs are operational.
- Interpreter execution is accessible through REST endpoints.
- Input, output, and diagnostics are correctly returned.
- Execution limits and safety controls are implemented.
- APIs are documented and integration-tested.

---

### Phase 3 — Frontend and Product Experience

**Objective:** Build a polished browser-based RPGLE playground that provides an intuitive programming and learning experience.

#### 3.1 Frontend Foundation
- React application.
- TypeScript integration.
- Tailwind CSS.
- Responsive application layout.
- Reusable UI components.

#### 3.2 Code Editor
- Monaco Editor integration.
- RPGLE syntax highlighting.
- Code editing and formatting experience.
- Line numbering.
- Editor themes.
- Source format selection.
- Basic code navigation.

#### 3.3 Execution Interface
- Run program functionality.
- Stop execution functionality.
- Backend API integration.
- Standard input panel.
- Execution output console.
- Error and diagnostic panel.
- Execution status indicators.

#### 3.4 Learning Experience
- Example RPGLE programs.
- Ready-to-run code samples.
- Beginner-friendly learning tutorials.
- Language feature references.
- Helpful error messages.

#### 3.5 Program Management
- Program file explorer.
- Create and manage program files.
- Save and load programs.
- Program organization.
- Execution history, if required.

#### 3.6 Product Quality
- Responsive UI.
- Consistent design system.
- Loading and error states.
- Frontend testing.
- End-to-end testing.
- Deployment and release preparation.

**Phase 3 Completion Criteria**
- Users can write RPGLE code in the browser.
- Users can execute supported programs.
- Output and diagnostics are displayed correctly.
- Example programs are accessible.
- Frontend and backend work together reliably.
- The application is ready for demonstration and deployment.

---

## 3. Technology Stack

| Layer | Technology |
|---|---|
| Programming Language | Java 21 |
| Interpreter | Custom Java Interpreter |
| Build Tool | Apache Maven |
| Testing | JUnit 5 |
| Backend | Spring Boot |
| API Architecture | REST |
| API Documentation | OpenAPI / Swagger |
| Frontend | React + TypeScript |
| Code Editor | Monaco Editor |
| Styling | Tailwind CSS |
| Version Control | Git + GitHub |

*Technology choices may be refined as implementation requirements evolve.*

---

## 4. High-Level System Architecture

```text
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
       |   Lexer                |
       |   Parser               |
       |   AST                  |
       |   Runtime Environment  |
       |   Execution Engine     |
       +------------------------+
                   |
                   v
       +------------------------+
       |   Execution Result     |
       |                        |
       |   Program Output       |
       |   Diagnostics          |
       |   Execution Status     |
       +------------------------+
```

The architecture separates language processing, program execution, backend APIs, and frontend presentation to support maintainability and future extensibility.

---

## 5. Current Implementation Status

**Last updated: 11 December 2026**

### Completed and Verified

| Component | Current Status |
|---|---|
| Java 21 + Maven setup | Implemented |
| Lexer and token generation | Implemented |
| Token position tracking | Implemented |
| AST foundation | Implemented |
| Arithmetic expression parsing | Implemented |
| Comparison operators | Implemented |
| Variable declarations | Basic subset implemented |
| Assignment statements | Implemented |
| DSPLY statements | Implemented |
| IF / ELSE statements | Implemented |
| DOW loops | Implemented |
| Runtime environment | Implemented |
| Interpreter execution engine | Implemented |
| Runtime error handling | Basic implementation |
| Loop iteration protection | Implemented |

### Pending Development

- Logical operators.
- Expanded RPGLE data types and semantics.
- Fixed-format parsing.
- Procedures and subprocedures.
- Built-in Functions.
- Improved runtime diagnostics.
- Broader language compatibility.
- Backend APIs.
- Frontend application.

### Automated Testing

**Latest verified test execution:**

| Metric | Result |
|---|---:|
| Total tests | 109 |
| Passed | 109 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |

All 109 automated tests passed in the latest verified Maven test run.

---

## 6. Repository Structure

```text
rpgle-playground/
│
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
│
├── backend/                 # Planned - Phase 2
│
├── frontend/                # Planned - Phase 3
│
└── README.md
```

The backend and frontend directories represent planned components and may be introduced as their respective phases begin.

---

## 7. Getting Started

### Prerequisites

- Java 21
- Apache Maven 3.9+
- Git

### Clone Repository

```bash
git clone https://github.com/prathamsen2004/rpgle-playground.git
cd rpgle-playground
```

### Build Interpreter

```bash
cd interpreter/rpgle-interpreter
mvn clean package
```

### Run Automated Tests

```bash
mvn test
```

---

## 8. Development Principles

The project follows these engineering principles:

- Modular and maintainable architecture.
- Clear separation of concerns.
- Test-driven verification of core functionality.
- Explicitly documented language compatibility.
- Consistent error handling and diagnostics.
- Secure execution boundaries.
- Incremental feature development.
- Version-controlled implementation milestones.

---

## 9. Future Enhancements

Potential future improvements include:

- Expanded RPGLE language compatibility.
- More advanced RPGLE data structures and operations.
- IBM i integration through an authorized compiler or execution environment, if available.
- Advanced debugging capabilities.
- Step-by-step execution.
- Variable inspection.
- Execution history and saved programs.
- Interactive learning exercises.
- Additional language documentation and tutorials.

These enhancements are exploratory and are not part of the current completed implementation.

---

## 10. Development Roadmap Summary

| Phase | Focus | Status |
|---|---|---|
| Phase 1 | Core Interpreter Engine | In Progress |
| Phase 2 | Backend & Execution Platform | Planned |
| Phase 3 | Frontend & Product Experience | Planned |

**Development Strategy:** Complete and validate the core interpreter before building the backend execution platform, and complete the backend before beginning frontend integration.

---

## Project Goal

The ultimate goal of RPGLE Playground is to make RPGLE programming more accessible through a modern development experience while building a technically sound, extensible, and reliable execution platform.

**Built with Java. Designed for learning. Engineered for extensibility.**
