<div align="center">
  <h1>RSS Document Generator</h1>
  <p><strong>Full-stack multi-format platform for template management and dynamic document generation (DOCX, ODT, PDF, PDF/A-2b, PDF/UA, XLSX, ODS, HTML, XML, JSON, CSV, and TXT)</strong></p>

  <p><a href="./README.pt-br.md">Leia em Português (PT-BR)</a></p>

  [![Status](https://img.shields.io/badge/Status-In%20Development-yellow?style=flat-square)](#)
  [![Java](https://img.shields.io/badge/Java-26-orange?style=flat-square&logo=openjdk)](https://openjdk.org/)
  [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.4-brightgreen?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
  [![Angular](https://img.shields.io/badge/Angular-22.3.3-DD0031?style=flat-square&logo=angular)](https://angular.dev/)
  [![Angular Material](https://img.shields.io/badge/Angular%20Material-22.3.3%20(M3)-3F51B5?style=flat-square&logo=angular)](https://material.angular.dev/)
  [![TypeScript](https://img.shields.io/badge/TypeScript-6.0-3178C6?style=flat-square&logo=typescript)](https://www.typescriptlang.org/)
  [![MongoDB](https://img.shields.io/badge/MongoDB-GridFS-47A248?style=flat-square&logo=mongodb)](https://www.mongodb.com/)
  [![Gotenberg](https://img.shields.io/badge/Gotenberg-8-2496ED?style=flat-square&logo=docker)](https://gotenberg.dev/)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)
</div>

---

> [!WARNING]
> **Active development (WIP):** this repository is still under active development and validation. Although it includes automated unit tests, the full end-to-end flow has not yet been validated in a production environment and may change without prior notice.

**RSS Document Generator** is a full-stack monorepo designed for managing enterprise document templates with **automatic variable extraction**, dynamic **binary streaming** generation, **Base64 image embedding**, **sequential and per-page dynamic lists**, optional **auditable history** stored in MongoDB GridFS, and a **modern web interface** built with Angular 22 + Angular Material (Material Design 3 with light/dark theme persisted via `@rssbr/state-store`).

---

## Architecture Overview

```mermaid
flowchart LR
    User["Browser"] --> Web["rss-doc-generator-web\nAngular 22 + Material 3\n(Nginx :4200)"]
    Web -- "/api/v1/*" --> Api["rss-doc-generator-api\nSpring Boot 4 + Java 26\n(Hexagonal :8080)"]
    Api --> Mongo[("MongoDB 8 + GridFS\nTemplates & History")]
    Api -- "Office / HTML -> PDF / PDF/A" --> Gotenberg["Gotenberg 8\n(LibreOffice + Chromium :3000)"]
```

---

## Monorepo Structure

| Module | Responsibility | Key Features | Documentation |
| :--- | :--- | :--- | :--- |
| [`rss-doc-generator-api`](./rss-doc-generator-api) | REST API (18 endpoints) | Hexagonal Architecture, variable extraction, POI-TL, JXLS, FreeMarker, PDF conversion via Gotenberg, GridFS streaming, Spring pagination, OpenAPI/Swagger | [API README](./rss-doc-generator-api/README.md) |
| [`rss-doc-generator-web`](./rss-doc-generator-web) | Web SPA Interface | Standalone + Zoneless + Signals + Signal Forms (`FormValueControl`), `rxResource`, `linkedSignal`, Material 3 light/dark theme (`@rssbr/state-store`), encapsulated components under `shared/` | [Web README](./rss-doc-generator-web/README.md) |
| [`docker-compose.yml`](./docker-compose.yml) | Full-Stack Orchestration | Runs `mongodb`, `gotenberg`, `rss-doc-generator-api`, and `rss-doc-generator-web` with healthchecks and persistent volumes | — |

```text
rss-doc-generator/
├── README.md
├── README.pt-br.md
├── LICENSE
├── docker-compose.yml          # Full stack (MongoDB + Gotenberg + API + Web)
├── rss-doc-generator-api/      # Spring Boot 4 / Java 26 Backend (Hexagonal Architecture)
└── rss-doc-generator-web/      # Angular 22.3.3 / Angular Material (M3) Frontend
```

---

## Tech Stack

| Layer | Technologies | Versions |
| :--- | :--- | :--- |
| **Backend** | Java, Spring Boot, Spring Data MongoDB (GridFS), Virtual Threads, Bean Validation, Springdoc OpenAPI, Actuator | Java 26 / Spring Boot 4.0.4 |
| **Document Engines** | POI-TL (`.docx`), JXLS (`.xlsx`), OpenDocument + FreeMarker (`.odt`, `.ods`), FreeMarker + Jackson 3 (`.html`, `.xml`, `.json`, `.csv`, `.txt`), Gotenberg (LibreOffice + Chromium → PDF, PDF/A-2b, and PDF/UA) | Gotenberg 8 |
| **Frontend** | Angular (Standalone, Zoneless, Signals, Signal Forms, `rxResource`, `linkedSignal`), Angular Material (M3), `@rssbr/state-store`, TypeScript, SCSS | Angular 22.3.3 / TS 6.0 |
| **Quality & Testing** | JUnit 5, Mockito, MockMvc, Testcontainers (MongoDB 8), JaCoCo 0.8.15, strict Checkstyle (API) • Vitest + V8 coverage (100% lines), ESLint 10 (`angular-eslint` + `typescript-eslint` strict), Stylelint 18, Prettier 3 (Web) | 129 API tests + 81 Web tests |
| **Database & Infra** | MongoDB + GridFS, Multi-stage Docker, Docker Compose, Nginx 1.27 (SPA + `/api/` proxy) | MongoDB 8 / Nginx 1.27 |

---

## Supported Formats

> **Government & long-term archiving ready:** native support for **PDF/A-2b (ISO 19005-2)**, **PDF/UA accessibility (ISO 14289)**, open standards **ODT/ODS (ISO/IEC 26300 / e-PING)**, validated **JSON** for Open Data portals, and configurable **charset (`UTF_8`, `UTF_8_BOM`, `ISO_8859_1`, `WINDOWS_1252`) + line endings (`LF`, `CRLF`)** for legacy system and Excel integration.

| Template (Input) | Engine | Supported Output | Highlights |
| :--- | :--- | :--- | :--- |
| **Word (`.docx`)** | POI-TL | `DOCX`, `PDF`, `PDFA` *(+ `pdfUa`)* | Text, Base64 images (`{{@logo}}`), dynamic tables, sequential `lista`, and page-break `listaPaginas` |
| **OpenDocument Text (`.odt`)** | OpenDocument XML + FreeMarker | `ODT`, `PDF`, `PDFA` *(+ `pdfUa`)* | ISO/IEC 26300 open standard (LibreOffice Writer / e-PING) with XML-valid `[#list]` syntax and `${@logo}` images |
| **Excel (`.xlsx`)** | JXLS | `XLSX`, `PDF`, `PDFA` *(+ `pdfUa`)* | Preserves styles/formulas, `jx:each` lists, `multisheet` tabs, and PDF export via LibreOffice |
| **OpenDocument Calc (`.ods`)** | OpenDocument XML + FreeMarker | `ODS`, `PDF`, `PDFA` *(+ `pdfUa`)* | ISO/IEC 26300 open spreadsheet (LibreOffice Calc / e-PING) with row and sheet repetition |
| **HTML (`.html`)** | FreeMarker + Gotenberg Chromium | `HTML`, `PDF`, `PDFA` *(+ `pdfUa`)* | Emails (XSS auto-escape) and pixel-accurate CSS/Flex/Grid PDFs via Chromium |
| **XML (`.xml`)** | FreeMarker | `XML` | Service integrations (NF-e, eSocial, SOAP) with valid XML auto-escape and configurable charset/CRLF |
| **JSON (`.json`)** | FreeMarker + Jackson 3 | `JSON` | Open Data portals and REST integrations with automatic output JSON syntax validation |
| **CSV (`.csv`)** | FreeMarker | `CSV` | Tabular export supporting `UTF_8_BOM` (Excel), `ISO_8859_1`, `WINDOWS_1252`, and `CRLF` |
| **TXT (`.txt`)** | FreeMarker | `TXT` | Plain-text reports, messages, and fixed-width files (CNAB/SPED) with configurable encoding and `CRLF` |

---

## Getting Started

### Option 1 — Full Stack with Docker Compose (Recommended)

Requires only **Docker** and **Docker Compose**:

```bash
docker compose up --build
```

Run in detached mode:

```bash
docker compose up -d --build
```

Stop containers (or also remove the MongoDB volume with `-v`):

```bash
docker compose down
# or clean MongoDB data:
docker compose down -v
```

> **Optional environment variables:** customize ports and credentials via `WEB_PORT`, `API_PORT`, `MONGO_PORT`, `GOTENBERG_PORT`, `MONGO_USER`, `MONGO_PASSWORD`, `MONGO_DB`, `SWAGGER_ENABLED`, and `WEB_BUILD_CONFIG`. By default, the frontend runs on `http://localhost:4200` and the API on `http://localhost:8080`.

---

### Option 2 — Local Development Setup

#### Prerequisites
- **Java JDK 26**
- **Node.js `^22.22.3` or `^24.15.0`+** and **npm 10+**
- **Docker & Docker Compose** (for MongoDB and Gotenberg)

#### 1. Start the API (`rss-doc-generator-api`)

```bash
cd rss-doc-generator-api
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

On Windows (PowerShell):

```powershell
cd rss-doc-generator-api
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=local'
```

> With the `local` profile, `spring-boot-docker-compose` automatically starts **MongoDB** and **Gotenberg**. If you prefer starting only infrastructure manually from the root folder, run `docker compose up -d mongodb gotenberg`.

#### 2. Start the Frontend (`rss-doc-generator-web`)

In another terminal:

```bash
cd rss-doc-generator-web
npm install
npm start
```

---

## Configured Environments

Both applications share the same 5 environment profiles:

| Environment | API (`SPRING_PROFILES_ACTIVE`) | Web (`--configuration=...`) | Purpose |
| :--- | :--- | :--- | :--- |
| **`local`** | `application-local.yaml` | `environment.local.ts` | Local machine development (`localhost:8080` / `localhost:4200`) |
| **`dev`** | `application-dev.yaml` | `environment.dev.ts` | Shared development environment (`/api/v1`) |
| **`hml`** | `application-hml.yaml` | `environment.hml.ts` | Staging / QA environment (`/api/v1`) |
| **`test`** | `application-test.yaml` | `environment.test.ts` | Automated test execution (JUnit / Vitest) |
| **`prod`** | `application-prod.yaml` | `environment.prod.ts` | Production build (Swagger disabled by default) |

---

## Useful Quality & Testing Commands

### Backend (`rss-doc-generator-api`)
```bash
cd rss-doc-generator-api
./mvnw test                # Run tests + generate HTML reports (Surefire & JaCoCo)
./mvnw test -Popen-reports # Run tests and automatically open HTML reports in your browser
./mvnw package -DskipTests
```
- **Unit Test HTML Report:** `rss-doc-generator-api/target/reports/surefire-report.html`
- **Code Coverage HTML Report (JaCoCo):** `rss-doc-generator-api/target/site/jacoco/index.html`

### Frontend (`rss-doc-generator-web`)
```bash
cd rss-doc-generator-web
npm run lint              # ESLint 10 (TS + HTML + Accessibility) + Stylelint 18 (SCSS)
npm run format:check      # Check Prettier formatting
npm run test:ci           # Run Vitest + generate HTML reports (V8 Coverage + Vitest + JUnit)
npm run test:report       # Run tests and open the HTML coverage report in your browser
npm run build             # Production build (or build:dev / build:hml / build:local)
```
- **Coverage HTML Report (V8):** `rss-doc-generator-web/coverage/rss-doc-generator-web/index.html`
- **Test HTML Report (Vitest):** `rss-doc-generator-web/reports/vitest/index.html` *(preview via `npm run test:report:vitest`)*

---

## Useful URLs

| Service | URL |
| :--- | :--- |
| **Web Application (Angular)** | `http://localhost:4200` |
| **API Base URL** | `http://localhost:8080/api/v1` |
| **Swagger UI** | `http://localhost:8080/swagger-ui.html` |
| **OpenAPI Docs (JSON)** | `http://localhost:8080/v3/api-docs` |
| **Actuator Health (MongoDB + Gotenberg)** | `http://localhost:8080/actuator/health` |

---

## Detailed Documentation

- [Full `rss-doc-generator-api` documentation](./rss-doc-generator-api/README.md) — details on all **18 endpoints**, sample payloads, hexagonal architecture, and template rules.
- [Full `rss-doc-generator-web` documentation](./rss-doc-generator-web/README.md) — pages, Material 3 light/dark theme, encapsulated components (`shared/buttons`, `shared/inputs`), Signal Forms, linting, and tests.

<div align="center">
  <hr>
  <p>Developed with 💻 and ☕ by <strong>Rodrigo S. Santos</strong></p>
  <img src="https://img.shields.io/badge/Location-Imbé%2C%20RS-blue?style=flat-square&logo=googlemaps&logoColor=white" alt="Location">
  <a href="mailto:rodrigoss.br%40gmail.com" target="_blank">
    <img src="https://img.shields.io/badge/Email-rodrigoss.br%40gmail.com-green?style=flat-square&logo=gmail&logoColor=white" alt="Email">
  </a>
  <a href="./LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square&logo=opensourceinitiative&logoColor=white" alt="License: MIT">
  </a>
  <p>© 2026 All rights reserved.</p>
</div>
