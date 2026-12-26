# AGENTS.md — RSS Document Generator API (Java 26 + Spring Boot 4)

Persistent rules and engineering guardrails for AI coding agents working on `rss-doc-generator-api`, combining Hexagonal Architecture with Spring AI agentic workflow best practices (strict type-safe contracts, progressive-disclosure skills, security hardening, and mandatory build/test verification loops).

## 1. Tech Stack & Runtime

- **Language:** Java `26` (Virtual Threads enabled)
- **Framework:** Spring Boot `4.0.4` (Web MVC, Validation, Actuator, Cache, Data MongoDB + GridFS, Docker Compose)
- **Document Engines:** POI-TL `1.12.2` (`.docx`), JXLS `3.2.0` (`.xlsx`), OpenDocument XML + FreeMarker (`.odt` / `.ods`), Apache FreeMarker (`.html` / `.xml` / `.csv` / `.txt`), Gotenberg `8` (LibreOffice + Chromium → PDF, PDF/A-2b, PDF/UA).
- **Database & Binary Storage:** MongoDB `8` + GridFS (`document_templates`, `generated_documents`, `audit_logs`).
- **OpenAPI / Tooling:** Springdoc OpenAPI 3 (`3.3.0`) — keep `@Operation` and `@Schema` descriptions clear so both humans and AI/MCP API clients can inspect contracts accurately.
- **Quality Gates:** Checkstyle (`config/checkstyle/checkstyle.xml`, fails build on error), JUnit 5 + Mockito + MockMvc + Testcontainers, JaCoCo (`0.8.15`).

## 2. Hexagonal Architecture & Package Boundaries

```text
src/main/java/br/com/rss/docgenerator/
  core/
    domain/        # Pure immutable domain models & enums (no Spring/Mongo coupling)
    exception/     # Domain & HTTP-mapped exceptions
    ports/in/      # Inbound use-case port interfaces
    ports/out/     # Outbound port interfaces (persistence, GridFS, engines, PDF converter)
    usecase/       # Application use cases (templates, generation, history, audit logs)
    validator/     # Input & template validators
  adapters/
    in/rest/       # REST controllers, request/response records, GlobalExceptionHandler (RFC 7807)
    out/engine/    # Format-specific template analyzers, generators, examples & Gotenberg adapter
    out/mongodb/   # Mongo documents, GridFS adapters, repositories
  config/          # Cache, properties, scheduling (retention cleanup), web (CORS, correlation filter, OpenAPI)
```

**Strict architectural rules:**
- `core/` must **never** depend on `adapters/`.
- Always stream binary downloads/uploads via `Resource` / GridFS — never load unbounded binaries into logs or list JSON responses.
- Return RFC 7807 `ProblemDetail` for all API errors via `GlobalExceptionHandler`.

## 3. Coding Style & Checkstyle (Mandatory)

`./mvnw verify` enforces `config/checkstyle/checkstyle.xml` with `failsOnError=true`:
- **UTF-8**, **4-space indentation**, **no tabs**.
- **Max line length: 125 characters** (except `package`, `import`, `http://`, `https://`).
- **No star imports (`*`), no unused imports, no redundant imports.**
- Always use braces `{}` on `if`/`for`/`while`, proper modifier order, `L` (uppercase) for long literals, simplified boolean expressions/returns.

## 4. Security, Template Hardening & Agentic Guardrails

- **FreeMarker SSTI Hardening:** Never weaken FreeMarker `TemplateClassResolver` (`ALLOWS_NOTHING_RESOLVER`), API builtin restrictions, or HTML/XML auto-escaping.
- **File & Format Validation:** Enforce allowed template extensions, MIME checks, and compatible output formats (`422` for incompatible conversions).
- **Page Breaks & Images:** Preserve `[[PAGE_BREAK]]` handling (`DOCX`, `ODT`, `HTML` only — never extracted as JSON variable) and Base64 image embedding (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`).
- **Audit & Retention:** Keep automatic audit logging (`TEMPLATE_*`, `DOCUMENT_GENERATED`, `DOCUMENT_GENERATION_FAILED`) and scheduled retention cleanup intact.
- **Spring AI / Future Agentic Integrations:** If adding LLM or Spring AI agent features (`ChatClient`, `@Tool`, MCP tools), prefer deterministic workflows over unconstrained loops, use typed Java `record` inputs/outputs, enforce timeouts/retry bounds, and isolate AI calls behind an outbound port in `core/ports/out/`.

## 5. Evaluator-Optimizer Verification Loop

After every Java change, **always** run the full verification gate before reporting completion:

```bash
# Linux / macOS
./mvnw verify --no-transfer-progress

# Windows PowerShell (ensure JDK 26 is active in JAVA_HOME)
.\mvnw.cmd verify --no-transfer-progress
```

Generated reports:
- Surefire HTML: `target/reports/surefire-report.html`
- JaCoCo Coverage: `target/site/jacoco/index.html`

Never commit or declare success if Checkstyle has > 0 violations or any test fails.
