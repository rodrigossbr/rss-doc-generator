# RSS Document Generator API (`rss-doc-generator-api`)

[Leia em Português (PT-BR)](./README.pt-br.md)

> [!WARNING]
> **Active development (WIP):** this API is still under active development and validation. Although it includes automated unit tests, it has not yet been tested end-to-end in a production environment and may change without prior notice.

Java + Spring Boot microservice for uploading **Word (`.docx`)**, **OpenDocument Text (`.odt`)**, **Excel (`.xlsx`)**, **OpenDocument Calc (`.ods`)**, **HTML (`.html`)**, **XML (`.xml`)**, **JSON (`.json`)**, **CSV (`.csv`)**, and **TXT (`.txt`)** templates and synchronously generating documents in **DOCX**, **ODT**, **XLSX**, **ODS**, **PDF**, **PDF/A-2b (`PDFA`)** *(with optional ISO 14289 `pdfUa`)*, **HTML**, **XML**, **JSON**, **CSV**, and **TXT** *(with configurable `charset` and `lineEnding`)*, built with Hexagonal Architecture (Ports & Adapters).

## Tech Stack

| Category | Technology | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language** | Java (OpenJDK / Temurin) | `26` | Runtime with Virtual Threads enabled |
| **Framework** | Spring Boot | `4.0.4` | Web, Validation, Actuator, Cache, Data MongoDB, and Docker Compose |
| **Word (`.docx`)** | POI-TL | `1.12.2` | Word template rendering (text, Base64 images, tables, and dynamic pages) |
| **Excel (`.xlsx`)** | JXLS | `3.2.0` | Excel template rendering preserving styles, formulas, and `jx:each` lists |
| **OpenDocument (`.odt` / `.ods`)** | OpenDocument XML + FreeMarker | `ISO 26300` | Native LibreOffice Writer/Calc templates (e-PING) with XML-valid `[#list]` syntax and OASIS `mimetype` |
| **HTML / XML / JSON / CSV / TXT** | Apache FreeMarker + Jackson 3 | `2.3.34` | Textual templates with auto-escape (HTML/XML), JSON validation, SSTI protection, and configurable `charset`/`CRLF` |
| **PDF / PDF/A / PDF/UA Conversion** | Gotenberg (LibreOffice + Chromium) | `8` | Converts `.docx`/`.odt`/`.xlsx`/`.ods` (LibreOffice) and `.html` (Chromium) → PDF, `PDF/A-2b`, and `PDF/UA` |
| **Database & Storage** | MongoDB + GridFS | `latest` | Metadata (`document_templates`, `generated_documents`) and binary streaming |
| **Documentation** | Springdoc OpenAPI 3 | `3.3.0` | Swagger UI (`/swagger-ui.html`) and `/v3/api-docs` specification |
| **Productivity & Quality** | Lombok & Checkstyle | `3.6.0` | Boilerplate reduction and code standards (`config/checkstyle/checkstyle.xml`) |

## Endpoints

### 1. Template Upload (`POST /api/v1/templates`)
`multipart/form-data`:
- `file` (required): `.docx`, `.odt`, `.xlsx`, `.ods`, `.html`, `.xml`, `.json`, `.csv`, or `.txt` file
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
- `GET /api/v1/template-examples` — list syntax guides, sample content, and download links for all supported formats (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `JSON`, `CSV`, and `TXT`)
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
      { "titulo": "Section 1", "texto": "Sequential block content" },
      { "titulo": "Section 2", "texto": "Second block rendered right below" }
    ],
    "listaPaginas": [
      { "titulo": "Annex 1", "logo": "data:image/png;base64,iVBORw0KGgo...", "texto": "Page 1" },
      { "titulo": "Annex 2", "logo": "data:image/png;base64,iVBORw0KGgo...", "texto": "Page 2" }
    ]
  }
}
```

Advanced JSON generation options:
- `pdfUa` (`boolean`, optional): enables **PDF/UA (ISO 14289)** accessibility tags when `outputFormat` is `PDF` or `PDFA`.
- `charset` (`UTF_8`, `UTF_8_BOM`, `ISO_8859_1`, `WINDOWS_1252`, optional): output character encoding for textual formats (`HTML`, `XML`, `JSON`, `CSV`, `TXT`).
- `lineEnding` (`LF`, `CRLF`, optional): line ending normalization for textual formats (ideal for Excel and legacy CNAB/SPED files).

When `"storeCopy": true`, a copy of the generated file is stored in MongoDB (`generated_documents` + GridFS) and its ID is returned in the `X-Generated-Document-Id` response header.

Stored copies and metadata endpoints:
- `GET /api/v1/documents/supported-types` — list supported template types (extension, MIME type, and allowed output formats)
- `GET /api/v1/documents` — paginated list (`PagedModel`) of stored document copies (`?page=0&size=20&sort=createdAt,desc&templateId=...&code=...`)
- `GET /api/v1/documents/{id}` — inspect metadata of a stored document copy
- `GET /api/v1/documents/{id}/download` — download a stored document copy
- `DELETE /api/v1/documents/{id}` — delete a stored copy (metadata + GridFS)

#### Template Capabilities
- **Automatic variable analysis on upload**: extracts variables (`TEXT`, `IMAGE`, `LIST`, `TABLE`, `SECTION`, with `repeatable` and nested `fields`), persists them in MongoDB, and returns them across query endpoints.
- **Base64 images (`{{@logo}}` in Word / `${@logo}` in ODT/ODS)**: accepts Data URIs (`data:image/png;base64,...`), raw Base64, or `{ "base64": "...", "width": 160, "height": 60 }` (or `widthCm`/`heightCm`), including inside dynamic lists and pages.
- **Sequential (`lista`) and per-page (`listaPaginas`) lists**:
  - **Word (blocks/pages)**: wrap content with `{{?lista}}...{{/lista}}` (no page break) or `{{?listaPaginas}}...{{/listaPaginas}}` with a page break (`Ctrl+Enter` in Word).
  - **Word (table rows)**: place `{{itens}}` on the table header row (e.g., `Product{{itens}}`) and `[field]` on the row below to avoid blank rows.
  - **Excel**: use `jx:each(items="itens" var="item" lastCell="...")` (or `multisheet` for multiple worksheets).
  - **OpenDocument (`.odt` / `.ods`)**: supports XML-valid `[#list lista as trecho]...[/#list]` syntax (opens and edits cleanly in LibreOffice) and `${@logo}`.
  - **Textual templates (`HTML`, `XML`, `JSON`, `CSV`, `TXT` — FreeMarker)**: support `${variable}`, `<#list itens as item>...</#list>`, and `<#if condition>...</#if>`, with HTML/XML auto-escape and Jackson 3 JSON output validation.

Format conversion rules:
- **`.docx`**, **`.odt`**, **`.xlsx`**, and **`.ods`** templates → generate the native format, **`PDF`**, or **`PDFA` (PDF/A-2b)** via Gotenberg LibreOffice (with optional `pdfUa`).
- **`.html`** templates → generate **`HTML`**, **`PDF`**, or **`PDFA` (PDF/A-2b)** via Gotenberg Chromium (with optional `pdfUa`).
- **`.xml`**, **`.json`**, **`.csv`**, and **`.txt`** templates → generate the same output format (with configurable `charset` and `lineEnding`). Requesting an incompatible output format returns `422 Unprocessable Entity`.

## Running Locally

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

> With the `local` profile and Docker running, `spring-boot-docker-compose` automatically starts **MongoDB** and **Gotenberg** (`infra/docker-compose.yml`). In production (`prod`), Docker Compose integration is disabled automatically.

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
