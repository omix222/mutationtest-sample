# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Java 17 + Maven project for learning mutation testing with PITest. Contains intentionally "weak" and "strong" test examples to demonstrate how mutation testing reveals test quality issues that line coverage alone cannot detect.

## Commands

```bash
# Build and run all tests
mvn clean test

# Run a single test class
mvn test -Dtest=CalculatorTest

# Run a single test method
mvn test -Dtest=CalculatorTest#addsPositiveNumbers

# Run mutation testing (all classes)
mvn org.pitest:pitest-maven:mutationCoverage

# Run mutation testing for a specific class
mvn org.pitest:pitest-maven:mutationCoverage \
  -DtargetClasses="com.example.mutation.Calculator" \
  -DtargetTests="com.example.mutation.CalculatorTest"

# View mutation testing report
open target/pit-reports/index.html
```

## Architecture

All production code is in `com.example.mutation` package. Each class demonstrates specific mutation patterns:

- **Calculator** — arithmetic/boundary mutations (+→-, >→>=)
- **PriceCalculator** — business logic with compound conditions; has two test files: `WeakTest` (intentionally poor, demonstrates anti-patterns) and `StrongTest` (improved version)
- **PasswordValidator** — validation with multiple conditions and a `ValidationResult` record
- **FizzBuzz** — classic example for conditional/return value mutations
- **BookingSystem** — reservation lifecycle with state management, compound conditions (&&/||), collection operations, and void call deletion mutations
- **BankAccount** — deposit/withdraw/transfer with transaction history; demonstrates void call deletion, increment mutations (+=, -=), and exception handling mutations
- **DateRangeChecker** — date range overlap, business day calculation, period categorization (enum); demonstrates complex boundary condition mutations and negation mutations

## Key Design Decisions

- `PriceCalculatorWeakTest` exists intentionally as a bad example — do not "fix" it to be stronger. It demonstrates how high line coverage can coexist with low mutation scores.
- PITest is configured with `DEFAULTS` mutator group and `timestampedReports=false` for stable report paths.
- Documentation in `docs/MUTATION_TESTING_GUIDE.md` is in Japanese and serves as the learning guide.

## Tech Stack

- Java 17, Maven
- JUnit 5.10.3
- PITest 1.15.8 + pitest-junit5-plugin 1.2.1
