# Changelog

All notable changes to **RSS Document Generator** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-22

### Added
- **Multi-format Document Generation API (`rss-doc-generator-api`)** built with Java 26, Spring Boot 4.0.4, MongoDB 8 (GridFS), Gotenberg 8, and Hexagonal Architecture (20 REST endpoints + OpenAPI/Swagger):
  - Template upload, editing, file replacement, download, paginated listing, and deletion across **8 formats**: `DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `CSV`, and `TXT`.
  - Automatic variable extraction on upload (`TEXT`, `IMAGE`, `LIST`, `TABLE`, `SECTION`, repeatable blocks, and nested fields) and automatic sample JSON payload generation (`/example-payload`).
  - Dedicated `/api/v1/template-examples` endpoints providing interactive syntax guides and downloadable sample templates for every supported format.
  - Native Base64-to-binary image embedding for `DOCX` (POI-TL), `ODT` & `ODS` (OpenDocument `Pictures/` + `manifest.xml`), `XLSX` (JXLS + Apache POI EMU anchors), and `HTML` (Data URIs).
  - Universal `[[PAGE_BREAK]]` page-break marker support for `DOCX`, `ODT`, and `HTML`.
  - PDF, `PDF/A-2b` (`PDFA`), and optional `PDF/UA` (ISO 14289) conversion via Gotenberg (LibreOffice + Chromium) with SSRF deny-list protection.
  - Configurable `charset` (`UTF_8`, `UTF_8_BOM`, `ISO_8859_1`, `WINDOWS_1252`) and `lineEnding` (`LF`, `CRLF`) for textual formats (`HTML`, `XML`, `CSV`, `TXT`).
  - Optional stored copies in MongoDB GridFS (`storeCopy = true`) with history pagination, input-data inspection, re-download, and deletion.
  - Persistent audit trail (`audit_logs` collection + `GET /api/v1/audit-logs`) tracking template CRUD and document generation events (success/error) with `X-Request-Id` correlation.
  - Configurable scheduled retention cleanup jobs (`GeneratedDocumentRetentionJob` and `AuditLogRetentionJob`) and live policy endpoint (`GET /api/v1/documents/retention-policy`).
  - Sliding-window rate limiting on `/api/v1/documents/generate`, RFC 7807 `ProblemDetail` error responses, Checkstyle validation, and JaCoCo coverage reporting.
- **Web Interface (`rss-doc-generator-web`)** built with Angular 22.3.3 (Standalone, Zoneless, Signals, Signal Forms, `rxResource`), Angular Material M3, TypeScript 6, and `@rssbr/state-store`:
  - **Home (`/home`)**: platform overview with official brand identity, 3-step workflow, 8-format capability matrix, and module shortcuts.
  - **Templates (`/templates`)**: paginated management, upload/edit dialog, extracted variable tags, download, and quick generation launch.
  - **Generate Document (`/generate`)**: dynamic output formats, PDF/UA and text encoding controls, auto-loaded sample JSON with validation/formatting, local Image → Base64 clipboard helper, and contextual retention notices.
  - **History (`/history`)**: stored GridFS copies with input-data audit dialog, re-download, deletion, and active retention banner.
  - **Audit Logs (`/logs`)**: paginated event trail with filters (event type, status, template code), `requestId` copy, and active log retention banner.
  - **Examples & Syntax (`/examples`)**: tabbed syntax documentation and one-click sample template downloads for all 8 formats.
  - Material Design 3 **Dark (default) / Light theme** switcher persisted in `localStorage` with cross-tab sync, plus institutional footer and responsive layout.
- **Docker & CI Infrastructure**:
  - Full-stack `docker-compose.yml` (MongoDB 8, Gotenberg 8, API, Nginx SPA with `/api/` and Swagger proxies), `.dockerignore` files, and GitHub Actions CI workflow (`.github/workflows/ci.yml`).
