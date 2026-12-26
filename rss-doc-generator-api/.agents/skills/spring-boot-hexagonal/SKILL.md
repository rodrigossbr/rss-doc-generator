---
name: spring-boot-hexagonal
description: Step-by-step procedural workflow for extending document engines, template analyzers, Gotenberg conversions, or REST endpoints in rss-doc-generator-api (Java 26 + Spring Boot 4 + Hexagonal Architecture + Checkstyle + JUnit 5).
---

# Spring Boot 4 Hexagonal Development Skill (`rss-doc-generator-api`)

Use this skill when modifying document engines, template upload/analysis, PDF conversion, audit logs, or REST endpoints in `rss-doc-generator-api`.

## 1. Extending Document Formats or Template Engines
1. Keep format capabilities synchronized across `TemplateType` / `OutputFormat` enums, variable analyzers, document generators, and `template-examples` under `adapters/out/engine/`.
2. Maintain strict FreeMarker security (`ALLOWS_NOTHING_RESOLVER`, auto-escape for HTML/XML) and never expose internal Java classes to templates.
3. Preserve `[[PAGE_BREAK]]` handling (`DOCX`, `ODT`, `HTML` only) and Base64 image decoding (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`).
4. Ensure generated outputs stream cleanly through `Resource` / GridFS and set accurate `Content-Type`, `Content-Disposition`, and `Content-Length` headers.

## 2. Modifying REST Endpoints & Audit Trails
1. Keep controllers thin in `adapters/in/rest/`; delegate orchestration to `core/usecase/`.
2. Use Java `record` DTOs with Jakarta Validation and Springdoc `@Operation` / `@Schema` metadata.
3. Record audit events in `audit_logs` for template lifecycle and document generation outcomes (success & failure).
4. Map errors cleanly to RFC 7807 `ProblemDetail` in `GlobalExceptionHandler`.

## 3. Verification Gate (Mandatory)
Run full Maven verification (Checkstyle + compile + tests + JaCoCo + package):

```bash
# Windows PowerShell (JDK 26)
$env:JAVA_HOME = 'C:\Users\db\.jdks\openjdk-26'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd verify --no-transfer-progress
```

Confirm `0 Checkstyle violations`, all tests green, and `BUILD SUCCESS`.
