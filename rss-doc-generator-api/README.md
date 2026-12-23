<div align="center">
  <img src="../rss-doc-generator-web/public/img/logo-with-name.png" alt="RSS Doc Generator" width="220" />
  <h1>RSS Document Generator — API</h1>
  <p><strong>Hexagonal Java + Spring Boot REST API for multi-format template management, dynamic binary streaming generation, PDF/A &amp; PDF/UA conversion, GridFS history, and audit logging</strong></p>

  <p><a href="./README.pt-br.md">Leia em Português (PT-BR)</a></p>

  [![Version](https://img.shields.io/badge/Version-1.0.0-brightgreen?style=flat-square)](../CHANGELOG.md)
  [![Live Demo](https://img.shields.io/badge/Live%20Demo-GitHub%20Pages-005cbb?style=flat-square&logo=githubpages)](https://rodrigossbr.github.io/rss-doc-generator/)
  [![Swagger API](https://img.shields.io/badge/Swagger%20API-Cloud%20Run-85EA2D?style=flat-square&logo=swagger&logoColor=black)](https://rss-doc-generator-api-906174670519.us-central1.run.app/swagger-ui.html)
  [![Java](https://img.shields.io/badge/Java-26-orange?style=flat-square&logo=openjdk)](https://openjdk.org/)
  [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.4-brightgreen?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
  [![MongoDB](https://img.shields.io/badge/MongoDB-8%20%2B%20GridFS-47A248?style=flat-square&logo=mongodb)](https://www.mongodb.com/)
  [![Gotenberg](https://img.shields.io/badge/Gotenberg-8-2496ED?style=flat-square&logo=docker)](https://gotenberg.dev/)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](../LICENSE)
</div>

---

> [!TIP]
> **Live API & Demo:** explore the interactive OpenAPI docs at **[Swagger UI (Google Cloud Run)](https://rss-doc-generator-api-906174670519.us-central1.run.app/swagger-ui.html)** or use the web UI at **[rodrigossbr.github.io/rss-doc-generator](https://rodrigossbr.github.io/rss-doc-generator/)**.
> *(Hosted on Google Cloud Run with scale-to-zero; the first request after idle periods may take a few seconds to warm up.)*

Java + Spring Boot microservice for uploading **Word (`.docx`)**, **OpenDocument Text (`.odt`)**, **Excel (`.xlsx`)**, **OpenDocument Calc (`.ods`)**, **HTML (`.html`)**, **XML (`.xml`)**, **CSV (`.csv`)**, and **TXT (`.txt`)** templates and synchronously generating documents in **DOCX**, **ODT**, **XLSX**, **ODS**, **PDF**, **PDF/A-2b (`PDFA`)** *(with optional ISO 14289 `pdfUa`)*, **HTML**, **XML**, **CSV**, and **TXT** *(with configurable `charset` and `lineEnding`)*, built with Hexagonal Architecture (Ports & Adapters).

## Tech Stack

| Category | Technology | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language** | Java (OpenJDK / Temurin) | `26` | Runtime with Virtual Threads enabled |
| **Framework** | Spring Boot | `4.0.4` | Web, Validation, Actuator, Cache, Data MongoDB, and Docker Compose |
| **Word (`.docx`)** | POI-TL | `1.12.2` | Word template rendering (text, Base64 images, tables, and dynamic pages) |
| **Excel (`.xlsx`)** | JXLS | `3.2.0` | Excel template rendering preserving styles, formulas, and `jx:each` lists |
| **OpenDocument (`.odt` / `.ods`)** | OpenDocument XML + FreeMarker | `ISO 26300` | Native LibreOffice Writer/Calc templates (e-PING) with XML-valid `[#list]` syntax and OASIS `mimetype` |
| **HTML / XML / CSV / TXT** | Apache FreeMarker | `2.3.34` | Textual templates with auto-escape (HTML/XML), SSTI protection, and configurable `charset`/`CRLF` |
| **PDF / PDF/A / PDF/UA Conversion** | Gotenberg (LibreOffice + Chromium) | `8` | Converts `.docx`/`.odt`/`.xlsx`/`.ods` (LibreOffice) and `.html` (Chromium) → PDF, `PDF/A-2b`, and `PDF/UA` |
| **Database & Storage** | MongoDB + GridFS | `8` | Metadata (`document_templates`, `generated_documents`, `audit_logs`) and binary streaming |
| **Documentation** | Springdoc OpenAPI 3 | `3.3.0` | Swagger UI (`/swagger-ui.html`) and `/v3/api-docs` specification |
| **Productivity & Quality** | Lombok & Checkstyle | `3.6.0` | Boilerplate reduction and code standards (`config/checkstyle/checkstyle.xml`) |

## Endpoints

### 1. Template Upload (`POST /api/v1/templates`)
`multipart/form-data`:
- `file` (required): `.docx`, `.odt`, `.xlsx`, `.ods`, `.html`, `.xml`, `.csv`, or `.txt` file
- `name` (required): friendly template name
- `code` (optional): unique slug code (generated from `name` if omitted)
- `description` (optional): template description

Other template management endpoints:
- `GET /api/v1/templates` — paginated list (`PagedModel`) of templates with optional filters (`?type=DOCX&search=contract&page=0&size=20&sort=createdAt,desc`)
- `GET /api/v1/templates/{id}` — fetch template metadata and extracted variables by ID
- `GET /api/v1/templates/{id}/download` — download the original template file (direct GridFS streaming)
- `PUT /api/v1/templates/{id}` — update metadata and/or replace the template file (re-extracts variables)
- `GET /api/v1/templates/code/{code}` — fetch template metadata and variables by unique code
- `GET /api/v1/templates/{id}/example-payload` — generate a ready-to-use JSON payload for `POST /api/v1/documents/generate`
- `GET /api/v1/templates/code/{code}/example-payload` — generate an example payload by unique code (supports `?outputFormat=PDF`)
- `DELETE /api/v1/templates/{id}` — delete metadata and GridFS binary

### 2. Sample Templates for Upload (`/api/v1/template-examples`)
- `GET /api/v1/template-examples` — list syntax guides, sample content, and download links for all supported formats (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `CSV`, and `TXT`)
- `GET /api/v1/template-examples/{type}` — fetch syntax guide and sample for a specific type
- `GET /api/v1/template-examples/{type}/download` — download a ready-to-upload working sample template file

### 3. Document Generation & History (`POST /api/v1/documents/generate`)
`application/json` (returns a binary stream `ResponseEntity<Resource>` with `Content-Type`, `Content-Disposition`, and `Content-Length`):

```json
{
  "code": "standard-contract",
  "outputFormat": "PDFA",
  "fileName": "contract-john",
  "storeCopy": true,
  "pdfUa": true,
  "data": {
    "cliente": "John Doe",
    "logo": "data:image/png;base64,iVBORw0KGgo...",
    "assinatura": {
      "base64": "iVBORw0KGgo...",
      "width": 160,
      "height": 60
    },
    "lista": [
      { "titulo": "Annex 1", "logo": "data:image/png;base64,iVBORw0KGgo...", "texto": "Page 1" },
      { "titulo": "Annex 2", "logo": "data:image/png;base64,iVBORw0KGgo...", "texto": "Page 2" }
    ]
  }
}
```

Advanced JSON generation options:
- `pdfUa` (`boolean`, optional): enables **PDF/UA (ISO 14289)** accessibility tags when `outputFormat` is `PDF` or `PDFA`.
- `charset` (`UTF_8`, `UTF_8_BOM`, `ISO_8859_1`, `WINDOWS_1252`, optional): output character encoding for textual formats (`HTML`, `XML`, `CSV`, `TXT`).
- `lineEnding` (`LF`, `CRLF`, optional): line ending normalization for textual formats (ideal for Excel and legacy CNAB/SPED files).

When `"storeCopy": true`, a copy of the generated file is stored in MongoDB (`generated_documents` + GridFS) and its ID is returned in the `X-Generated-Document-Id` response header.

Stored copies and metadata endpoints:
- `GET /api/v1/documents/supported-types` — list supported template types (extension, MIME type, and allowed output formats)
- `GET /api/v1/documents/retention-policy` — return the active retention and scheduled cleanup policy for stored copies and audit logs
- `GET /api/v1/documents` — paginated list (`PagedModel`) of stored document copies (`?page=0&size=20&sort=createdAt,desc&templateId=...&code=...`)
- `GET /api/v1/documents/{id}` — inspect metadata of a stored document copy
- `GET /api/v1/documents/{id}/download` — download a stored document copy
- `DELETE /api/v1/documents/{id}` — delete a stored copy (metadata + GridFS)

### 4. Audit Logs (`/api/v1/audit-logs`)
- `GET /api/v1/audit-logs` — paginated list (`PagedModel`) of automatic audit events stored in `audit_logs` (`TEMPLATE_CREATED`, `TEMPLATE_UPDATED`, `TEMPLATE_DELETED`, `DOCUMENT_GENERATED` with or without `storeCopy`, and `DOCUMENT_GENERATION_FAILED`), supporting optional filters (`?eventType=...&status=...&templateCode=...&templateId=...&requestId=...`) and configurable retention (`app.retention.audit-logs-days`, default `90` days).

#### Template Capabilities
- **Automatic variable analysis on upload**: extracts variables (`TEXT`, `IMAGE`, `LIST`, `TABLE`, `SECTION`, with `repeatable` and nested `fields`), persists them in MongoDB, and returns them across query endpoints.
- **Base64 images (`DOCX`, `ODT`, `XLSX`, `ODS`, and `HTML`)**:
  - **Word (`{{@logo}}`)**, **Excel (`${@logo}`)**, and **OpenDocument (`${@logo}` in `ODT`/`ODS`)**: accept Data URIs (`data:image/png;base64,...`), raw Base64, or `{ "base64": "...", "width": 64, "height": 64 }` (or `widthCm`/`heightCm`), including inside dynamic lists — automatically decoded and embedded as native binary images (OOXML `XSSFDrawing` in `.xlsx` and ODF `Pictures/` + `manifest.xml` in `.odt`/`.ods`).
  - **HTML (`<img src="${logo}" />`)**: accepts Data URIs (`data:image/png;base64,...`) directly as strings.
  - Pure data/text formats (`XML`, `CSV`, `TXT`) do **not** embed dynamic images.
- **Page break marker `[[PAGE_BREAK]]` (`DOCX`, `ODT`, and `HTML` only)**:
  - Place `[[PAGE_BREAK]]` anywhere in the template (standalone or inside a repeatable list) to force a native page break — it is **not** extracted as a JSON variable.
  - Spreadsheets (`XLSX`, `ODS`) use worksheets/tabs (`multisheet`), and `XML`, `CSV`, `TXT` are non-paginated formats.
- **Dynamic lists and tables**:
  - **Word (`DOCX`)**: `{{?lista}}...{{/lista}}` for blocks (add `[[PAGE_BREAK]]` inside for one item per page); `{{itens}}` on the table header row (e.g., `Product{{itens}}`) + `[field]` on the row below.
  - **OpenDocument (`ODT` / `ODS`)**: XML-valid `[#list lista as trecho]...[/#list]` syntax (opens and edits cleanly in LibreOffice Writer/Calc).
  - **Excel (`XLSX`)**: `jx:each(items="itens" var="item" lastCell="...")` (plus optional `multisheet` for multiple tabs).
  - **Textual templates (`HTML`, `XML`, `CSV`, `TXT` — FreeMarker)**: `${variable}`, `<#list itens as item>...</#list>`, and `<#if condition>...</#if>`, with HTML/XML auto-escape.

Format conversion rules:
- **`.docx`**, **`.odt`**, **`.xlsx`**, and **`.ods`** templates → generate the native format, **`PDF`**, or **`PDFA` (PDF/A-2b)** via Gotenberg LibreOffice (with optional `pdfUa`).
- **`.html`** templates → generate **`HTML`**, **`PDF`**, or **`PDFA` (PDF/A-2b)** via Gotenberg Chromium (with optional `pdfUa`).
- **`.xml`**, **`.csv`**, and **`.txt`** templates → generate the same output format (with configurable `charset` and `lineEnding`). Requesting an incompatible output format returns `422 Unprocessable Entity`.

## Running Locally

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

> With the `local` profile and Docker running, `spring-boot-docker-compose` automatically starts **MongoDB** and **Gotenberg** (`rss-doc-generator_infra`). In production (`prod`), Docker Compose integration is disabled automatically.

### Test & Coverage Reports

Running `./mvnw test` (or `.\mvnw.cmd test` on Windows) automatically generates:

- **Unit Tests HTML Report (Surefire):** `target/reports/surefire-report.html`
- **Code Coverage HTML Report (JaCoCo):** `target/site/jacoco/index.html` (also outputs `jacoco.xml` and `jacoco.csv` for CI/SonarQube)

To run tests and **automatically open both HTML reports in your default browser** (Windows, Linux, and macOS):

```bash
./mvnw test -Popen-reports
```

### Useful URLs

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI Docs:** `http://localhost:8080/v3/api-docs`
- **Health Check:** `http://localhost:8080/actuator/health`

<div align="center">
  <hr>
  <p>Developed with 💻 and ☕ by <strong>Rodrigo S. Santos</strong></p>
  <img src="https://img.shields.io/badge/Location-Imbé%2C%20RS-blue?style=flat-square&logo=googlemaps&logoColor=white" alt="Location">
  <a href="mailto:rodrigoss.br%40gmail.com" target="_blank">
    <img src="https://img.shields.io/badge/Email-rodrigoss.br%40gmail.com-green?style=flat-square&logo=gmail&logoColor=white" alt="Email">
  </a>
  <a href="../LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square&logo=opensourceinitiative&logoColor=white" alt="License: MIT">
  </a>
  <p>© 2026 All rights reserved.</p>
</div>
