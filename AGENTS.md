# AGENTS.md — rss-doc-generator

This repository contains the **RSS Doc Generator** platform split into two modules:

- `rss-doc-generator-api/` — Java / Spring Boot backend (Hexagonal Architecture, MongoDB, LibreOffice conversion, Swagger/OpenAPI).
- `rss-doc-generator-web/` — Angular 22 + Angular Material (M3) frontend (`@rssbr/state-store`, Vitest, ESLint, Stylelint, Prettier).

## Module-Specific Instructions

- When working on `rss-doc-generator-web/`, follow [`rss-doc-generator-web/AGENTS.md`](./rss-doc-generator-web/AGENTS.md) as the source of truth for Angular v22+ architecture, ESLint/Stylelint rules, Material M3 theming, and validation scripts (`npm run lint`, `npm run format:check`, `npm run test:ci`).
- When working on `rss-doc-generator-api/`, validate changes with `./mvnw test` or `./mvnw verify` inside `rss-doc-generator-api/`.
