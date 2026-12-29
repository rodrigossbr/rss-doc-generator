<div align="center">
  <img src="./public/img/logo-with-name.png" alt="RSS Doc Generator" width="220" />
  <h1>RSS Document Generator — Web</h1>
  <p><strong>Angular + Angular Material web interface for template management, dynamic document generation, history, audit logs, and syntax examples</strong></p>

  <p><a href="./README.pt-br.md">Leia em Português (PT-BR)</a></p>

  [![Version](https://img.shields.io/badge/Version-1.0.0-brightgreen?style=flat-square)](../CHANGELOG.md)
  [![Live Demo](https://img.shields.io/badge/Live%20Demo-GitHub%20Pages-005cbb?style=flat-square&logo=githubpages)](https://rodrigossbr.github.io/rss-doc-generator/?lang=en)
  [![Angular](https://img.shields.io/badge/Angular-22.3.3-DD0031?style=flat-square&logo=angular)](https://angular.dev/)
  [![Angular Material](https://img.shields.io/badge/Angular%20Material-22.3.3%20(M3)-3F51B5?style=flat-square&logo=angular)](https://material.angular.dev/)
  [![TypeScript](https://img.shields.io/badge/TypeScript-6.0-3178C6?style=flat-square&logo=typescript)](https://www.typescriptlang.org/)
  [![Vitest](https://img.shields.io/badge/Vitest-4-6E9F18?style=flat-square&logo=vitest)](https://vitest.dev/)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](../LICENSE)
</div>

---

Official frontend for **RSS Document Generator**, integrated with all REST endpoints of [`rss-doc-generator-api`](../rss-doc-generator-api/README.md).

> [!TIP]
> **Live Demo:** access the deployed web interface at **[rodrigossbr.github.io/rss-doc-generator](https://rodrigossbr.github.io/rss-doc-generator/?lang=en)** (connected to the Cloud Run demo API; the first request after idle periods may take a few seconds to wake up).

---

## Tech Stack

| Layer / Purpose | Technology | Version |
| :--- | :--- | :--- |
| **Framework** | Angular (Standalone + Signals + Zoneless + Signal Forms + `rxResource` + `linkedSignal`) | 22.3.3 |
| **UI & Design System** | Angular Material (Material Design 3, official light/dark palette) + CDK | 22.3.3 |
| **Persistent State** | `@rssbr/state-store` (theme preference in `localStorage` with `syncTabs`) | 2.0.0 |
| **Language** | TypeScript | 6.0 |
| **Styling** | SCSS (Angular Material M3 `--mat-sys-*` system tokens) | — |
| **HTTP Client** | `HttpClient` with binary streaming (`Blob`) and RFC 7807 `ProblemDetail` parsing | 22.3.3 |
| **Unit Testing** | Vitest (`@angular/build:unit-test`) | 4.0 |
| **Lint & Code Quality** | ESLint 10 (`angular-eslint` + `typescript-eslint` strict type-checked) + Stylelint 18 (SCSS) + Prettier 3 | 10 / 22.8 / 18 |
| **Build & Bundler** | Angular CLI / esbuild (`@angular/build:application`) | 22.3.1 |

---

## Features

- **Dark (default) / Light Theme (Material Design 3)**:
  - Defaults to dark mode with instant toggle in the top toolbar powered 100% by Angular Material M3 system tokens (`--mat-sys-*`), persisted in `localStorage` and synchronized across tabs with `@rssbr/state-store`.
- **Home (`/home`)**:
  - Platform overview with official brand logo, 3-step workflow summary, interactive 8-format capability matrix (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `CSV`, `TXT`), and quick-access shortcuts to every module.
- **Templates (`/templates`)**:
  - Paginated listing with type filtering (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `CSV`, `TXT`) and text search.
  - Upload new templates and edit metadata/replace template files via Material dialog.
  - Automatic display of API-extracted variables (text, image, list/table, conditional blocks).
  - Original file download, direct shortcut to document generation, and deletion with confirmation dialog.
- **Generate Document (`/generate`)**:
  - Template selector (or direct deep-link by code via `?code=...`).
  - Dynamic output format selection supported by each template (e.g., `DOCX`/`ODT`/`XLSX`/`ODS`/`HTML` → native, `PDF`, or `PDF/A-2b`).
  - Context-aware Signal Forms options: **PDF/UA (ISO 14289)** accessibility toggle for `PDF`/`PDF/A`, plus **encoding (`charset`)** and **line ending (`LF`/`CRLF`)** selectors for textual formats (`HTML`, `XML`, `CSV`, `TXT`).
  - Automatic loading of sample JSON payloads (`/example-payload`), JSON validation, and formatting.
  - Built-in helper to convert local images to Base64 Data URIs directly to the clipboard (shown automatically for image-capable formats: `DOCX`, `ODT`, `XLSX`, `ODS`, and `HTML`).
  - **"Save copy to history"** (`storeCopy`) toggle with contextual retention notice showing the live API cleanup policy, and streaming download honoring `Content-Disposition`.
- **History (`/history`)**:
  - Paginated lookup of generated copies stored in MongoDB/GridFS with filtering by template code and live retention policy banner.
  - Inspection of the exact JSON payload used during generation (audit dialog), streaming re-download, and deletion.
- **Audit Logs (`/logs`)**:
  - Paginated audit trail of template events (`TEMPLATE_CREATED`, `TEMPLATE_UPDATED`, `TEMPLATE_DELETED`) and document generations (`DOCUMENT_GENERATED` with or without `storeCopy`, and `DOCUMENT_GENERATION_FAILED`), with filters by event type, status, and template code, live log retention banner, and one-click `requestId` copy.
- **Examples & Syntax (`/examples`)**:
  - Interactive tabbed guide for all 8 supported template types (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `CSV`, `TXT`), showing syntax rules, sample templates, copyable JSON payloads, and one-click sample file downloads.

---

## Prerequisites

- **Node.js `^22.22.3` or `^24.15.0`+** and **npm 10+**
- [`rss-doc-generator-api`](../rss-doc-generator-api/README.md) running at `http://localhost:8080` (for local development)

---

## Getting Started

### 1. Install dependencies

```bash
cd rss-doc-generator-web
npm install
```

### 2. Start the development server

```bash
npm start
```

The app runs at `http://localhost:4200` using the `local` profile pointing to `http://localhost:8080/api/v1` (configured in [`src/environments/environment.local.ts`](./src/environments/environment.local.ts)).

### 3. Build by environment (`local`, `dev`, `hml`, `test`, `prod`)

```bash
npm run build        # Default production build (prod)
npm run build:dev    # Development build
npm run build:hml    # Staging build
npm run build:test   # Test build
npm run build:local  # Local build
```

Optimized bundles are generated in `dist/rss-doc-generator-web/browser`. For `dev`, `hml`, and `prod`, the default API base URL is `/api/v1`, ideal for serving behind a reverse proxy (Nginx, Traefik, API Gateway).

### 4. Unit Tests & Reports

```bash
npm test                   # Interactive watch mode
npm run test:ci            # Single run + HTML coverage, Vitest HTML, LCOV, and JUnit XML reports
npm run test:report        # Run tests and open the HTML coverage report in your browser
npm run test:report:open   # Open the already-generated HTML coverage report immediately
npm run test:report:vitest # Preview the interactive Vitest report (tests + coverage) over HTTP
```

Automatically generated reports:
- **HTML Coverage (V8):** `coverage/rss-doc-generator-web/index.html` (plus `lcov.info` for CI/SonarQube)
- **Vitest HTML Report:** `reports/vitest/index.html` (plus `reports/junit.xml`)

### 5. Linting & Formatting

```bash
npm run lint           # ESLint (TS + HTML templates + Accessibility) + Stylelint (SCSS)
npm run lint:fix       # Auto-fix supported lint issues
npm run format:check   # Check Prettier formatting
npm run format         # Format TS, HTML, SCSS, and JSON with Prettier
```

### 6. Docker (Nginx + `/api/` Proxy)

```bash
docker build -t rss-doc-generator-web --build-arg BUILD_CONFIG=prod .
docker run -p 4200:80 rss-doc-generator-web
```

---

## Folder Structure

```text
src/
├── environments/
│   ├── environment.default.ts         # Shared defaults typed with AppEnvironment
│   ├── environment.ts                 # Base file replaced via fileReplacements
│   ├── environment.local.ts           # Local environment (http://localhost:8080/api/v1)
│   ├── environment.dev.ts             # Development environment (/api/v1)
│   ├── environment.hml.ts             # Staging environment (/api/v1)
│   ├── environment.test.ts            # Automated testing environment
│   └── environment.prod.ts            # Production environment (/api/v1, swaggerUrl: null)
└── app/
    ├── core/
    │   ├── index.ts                   # Core barrel export (i18n, models, services, utils)
    │   ├── i18n/                      # PtBrMatPaginatorIntl (PT-BR Material paginator)
    │   ├── models/                    # 1 file per interface/type + index.ts
    │   ├── services/
    │   │   ├── index.ts
    │   │   ├── audit-log-api/         # AuditLogApiService + spec
    │   │   ├── document-api/          # DocumentApiService + spec
    │   │   ├── template-api/          # TemplateApiService + spec
    │   │   ├── template-example-api/  # TemplateExampleApiService + spec
    │   │   └── theme-store/           # ThemeStoreService (@rssbr/state-store) + spec
    │   └── utils/
    │       ├── index.ts
    │       ├── error/                 # ErrorUtil + spec
    │       └── file-download/         # FileDownloadUtil + spec
    ├── shared/
    │   ├── index.ts                   # Shared components barrel export
    │   ├── buttons/
    │   │   ├── index.ts
    │   │   ├── models/                # ButtonColor and ButtonAppearance
    │   │   ├── action-button/         # Reusable button (text, color, tooltip, icon, appearance, loading) + spec
    │   │   └── icon-button/           # Reusable icon button (icon, color, tooltip, ariaLabel) + spec
    │   ├── inputs/
    │   │   ├── index.ts
    │   │   ├── models/                # SelectOption<T>
    │   │   ├── text-input/            # FormValueControl<string> with automatic errors + spec
    │   │   ├── textarea-input/        # Multiline FormValueControl<string> + spec
    │   │   ├── select-input/          # Typed FormValueControl<T> + spec
    │   │   ├── toggle-input/          # FormCheckboxControl (MatSlideToggle) + spec
    │   │   └── search-input/          # Search FormValueControl<string> with clear button + spec
    │   └── components/
    │       ├── confirm-dialog/        # Material confirmation dialog + spec
    │       ├── empty-state/           # Reusable empty state with action slot + spec
    │       ├── retention-notice/      # Dynamic retention & cleanup policy banner + spec
    │       └── type-badge/            # Color-coded document format badge + spec
    ├── features/
    │   ├── home/
    │   │   └── home-page/             # Platform overview, workflow, supported formats, and module shortcuts + spec
    │   ├── templates/
    │   │   ├── templates-page/        # Listing, filters, extracted variables, and actions + spec
    │   │   └── template-dialog/       # Template upload/edit dialog + spec
    │   ├── generator/
    │   │   └── generator-page/        # Dynamic generation, sample JSON, and Base64 helper + spec
    │   ├── history/
    │   │   ├── history-page/          # Paginated document history + spec
    │   │   └── audit-data-dialog/     # Audit payload (inputData) dialog + spec
    │   ├── audit-logs/
    │   │   └── audit-logs-page/       # Paginated audit logs with filters and requestId copy + spec
    │   └── examples/
    │       └── examples-page/         # Interactive syntax guide and sample downloads + spec
    ├── app.ts / app.html / app.scss   # Responsive shell (MatSidenav + MatToolbar + theme toggle)
    ├── app.routes.ts                  # Lazy-loaded routes
    └── app.config.ts                  # Providers (Router, HttpClient, StateStoreConfig, pt-BR locale)
```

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
