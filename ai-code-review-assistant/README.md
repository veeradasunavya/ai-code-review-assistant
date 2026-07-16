# AI Code Review Assistant

A **rule-based Java code review engine** that scans Java source files, evaluates code quality against engineering best practices, and generates a **structured review report** with severity levels, line numbers, and actionable recommendations — the same kind of structured evaluation used when reviewing **AI-generated code**.

Built with **pure Java 17** (no framework dependencies) to demonstrate clean object-oriented design, the strategy pattern, and testable code.

## Why This Project

Modern development increasingly involves reviewing AI-generated code. This tool codifies a reviewer's checklist into automated rules, producing consistent, explainable feedback: what's wrong, where, how severe, and how to fix it.

## Detection Rules

| Rule                   | Severity | What it catches                                              |
|------------------------|----------|--------------------------------------------------------------|
| EmptyCatchBlockRule    | CRITICAL | `catch` blocks that silently swallow exceptions              |
| HardcodedSecretRule    | CRITICAL | Passwords, API keys, and tokens hardcoded in source          |
| BroadExceptionRule     | MAJOR    | Catching generic `Exception`/`Throwable`                     |
| LongMethodRule         | MAJOR    | Methods longer than a configurable threshold (default 40)    |
| SystemOutRule          | MINOR    | `System.out`/`System.err` used instead of a logger           |
| MagicNumberRule        | MINOR    | Unexplained numeric literals in logic                        |
| TodoCommentRule        | INFO     | Leftover `TODO`/`FIXME` comments                             |

Each rule implements a common `ReviewRule` interface (strategy pattern), so new rules can be added without touching the engine.

## Usage

```bash
# build
mvn package

# review a file or an entire directory
java -jar target/ai-code-review-assistant-1.0.0.jar path/to/SourceFile.java
java -jar target/ai-code-review-assistant-1.0.0.jar src/main/java
```

A Markdown report is written to `reports/review-report.md` and a summary is printed to the console:

```
==== Code Review Summary ====
Files reviewed : 12
Issues found   : 27  (CRITICAL: 2, MAJOR: 9, MINOR: 12, INFO: 4)
Quality score  : 71/100
Report         : reports/review-report.md
```

## Sample Output

```markdown
### UserService.java

| Line | Severity | Rule                | Finding                                   | Recommendation                         |
|------|----------|---------------------|-------------------------------------------|----------------------------------------|
| 42   | CRITICAL | EmptyCatchBlockRule | Empty catch block swallows the exception  | Log the exception or rethrow it        |
| 87   | MAJOR    | LongMethodRule      | Method 'processOrder' is 63 lines long    | Extract smaller, single-purpose methods |
```

## Design Highlights

- **Strategy pattern** — every rule is a pluggable `ReviewRule` implementation
- **Immutable findings** — `Issue` objects carry file, line, severity, message, recommendation
- **Weighted quality score** — CRITICAL issues cost far more than INFO
- **Unit-tested rules** — JUnit 5 tests cover each rule's positive and negative cases

## Running Tests

```bash
mvn test
```

## Roadmap

- Optional LLM integration for semantic review of flagged code sections
- HTML report output and CI (GitHub Actions) integration
- Configurable rule thresholds via YAML

## Author

**Veeradasu Navya** — Java Backend Developer
[LinkedIn](https://www.linkedin.com/in/navyaveeradasubackenddeveloper/)
