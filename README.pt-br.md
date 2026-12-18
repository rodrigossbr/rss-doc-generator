<div align="center">
  <h1>RSS Document Generator</h1>
  <p><strong>Plataforma full-stack multi-formato para gestão de templates e geração dinâmica de documentos (DOCX, ODT, PDF, PDF/A-2b, PDF/UA, XLSX, ODS, HTML, XML, JSON, CSV e TXT)</strong></p>

  <p><a href="./README.md">Read in English</a></p>

  [![Status](https://img.shields.io/badge/Status-Em%20Desenvolvimento-yellow?style=flat-square)](#)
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
> **Projeto em desenvolvimento ativo (WIP):** este repositório ainda está em fase de desenvolvimento e validação. Embora possua testes unitários automatizados, o fluxo completo ainda não passou por testes end-to-end em ambiente real/produção e pode sofrer alterações sem aviso prévio.

O **RSS Document Generator** é um monorepo full-stack projetado para cadastro de templates corporativos com **extração automática de variáveis**, geração dinâmica em **streaming binário**, suporte a **imagens em Base64**, **listagens sequenciais e por páginas**, **histórico opcional auditável** no MongoDB GridFS e **interface web moderna** em Angular 22 + Angular Material (Material Design 3 com tema claro/escuro persistido via `@rssbr/state-store`).

---

## Visão Geral da Arquitetura

```mermaid
flowchart LR
    User["Navegador"] --> Web["rss-doc-generator-web\nAngular 22 + Material 3\n(Nginx :4200)"]
    Web -- "/api/v1/*" --> Api["rss-doc-generator-api\nSpring Boot 4 + Java 26\n(Hexagonal :8080)"]
    Api --> Mongo[("MongoDB 8 + GridFS\nTemplates e Histórico")]
    Api -- "Office / HTML -> PDF / PDF/A" --> Gotenberg["Gotenberg 8\n(LibreOffice + Chromium :3000)"]
```

---

## Estrutura do Monorepo

| Módulo | Responsabilidade | Principais Recursos | Documentação |
| :--- | :--- | :--- | :--- |
| [`rss-doc-generator-api`](./rss-doc-generator-api) | API REST (18 endpoints) | Arquitetura Hexagonal, extração de variáveis, POI-TL, JXLS, FreeMarker, conversão PDF via Gotenberg, GridFS streaming, paginação Spring, OpenAPI/Swagger | [README da API](./rss-doc-generator-api/README.pt-br.md) |
| [`rss-doc-generator-web`](./rss-doc-generator-web) | Interface Web SPA | Standalone + Zoneless + Signals + Signal Forms (`FormValueControl`), `rxResource`, `linkedSignal`, tema claro/escuro Material 3 (`@rssbr/state-store`), componentes encapsulados em `shared/` | [README do Web](./rss-doc-generator-web/README.pt-br.md) |
| [`docker-compose.yml`](./docker-compose.yml) | Orquestração Full-Stack | Sobe `mongodb`, `gotenberg`, `rss-doc-generator-api` e `rss-doc-generator-web` com healthchecks e volume persistente | — |

```text
rss-doc-generator/
├── README.md
├── README.pt-br.md
├── LICENSE
├── docker-compose.yml          # Stack completa (MongoDB + Gotenberg + API + Web)
├── rss-doc-generator-api/      # Backend Spring Boot 4 / Java 26 (Arquitetura Hexagonal)
└── rss-doc-generator-web/      # Frontend Angular 22.3.3 / Angular Material (M3)
```

---

## Stack & Tecnologias

| Camada | Tecnologias | Versões |
| :--- | :--- | :--- |
| **Backend** | Java, Spring Boot, Spring Data MongoDB (GridFS), Virtual Threads, Bean Validation, Springdoc OpenAPI, Actuator | Java 26 / Spring Boot 4.0.4 |
| **Motores de Documento** | POI-TL (`.docx`), JXLS (`.xlsx`), OpenDocument + FreeMarker (`.odt`, `.ods`), FreeMarker + Jackson 3 (`.html`, `.xml`, `.json`, `.csv`, `.txt`), Gotenberg (LibreOffice + Chromium → PDF, PDF/A-2b e PDF/UA) | Gotenberg 8 |
| **Frontend** | Angular (Standalone, Zoneless, Signals, Signal Forms, `rxResource`, `linkedSignal`), Angular Material (M3), `@rssbr/state-store`, TypeScript, SCSS | Angular 22.3.3 / TS 6.0 |
| **Qualidade & Testes** | JUnit 5, Mockito, MockMvc, Testcontainers (MongoDB 8), JaCoCo 0.8.15, Checkstyle estrito (API) • Vitest + cobertura V8 (100% linhas), ESLint 10 (`angular-eslint` + `typescript-eslint` strict), Stylelint 18, Prettier 3 (Web) | 129 testes API + 81 testes Web |
| **Banco & Infraestrutura** | MongoDB + GridFS, Docker Multi-stage, Docker Compose, Nginx 1.27 (SPA + proxy `/api/`) | MongoDB 8 / Nginx 1.27 |

---

## Formatos Suportados

> **Pronto para governo e arquivamento legal:** suporte nativo a **PDF/A-2b (ISO 19005-2)**, acessibilidade **PDF/UA (ISO 14289)**, padrões abertos **ODT/ODS (ISO/IEC 26300 / e-PING)**, **JSON** validado para portais de Dados Abertos e **charset (`UTF_8`, `UTF_8_BOM`, `ISO_8859_1`, `WINDOWS_1252`) + quebra de linha (`LF`, `CRLF`)** configuráveis para integração com sistemas legados e Excel.

| Template (Entrada) | Motor | Saída Suportada | Destaques |
| :--- | :--- | :--- | :--- |
| **Word (`.docx`)** | POI-TL | `DOCX`, `PDF`, `PDFA` *(+ `pdfUa`)* | Texto, imagens em Base64 (`{{@logo}}`), tabelas dinâmicas, `lista` sequencial e `listaPaginas` com quebra de página |
| **OpenDocument Text (`.odt`)** | OpenDocument XML + FreeMarker | `ODT`, `PDF`, `PDFA` *(+ `pdfUa`)* | Padrão aberto ISO/IEC 26300 (LibreOffice Writer / e-PING) com sintaxe XML-válida `[#list]` e imagens `${@logo}` |
| **Excel (`.xlsx`)** | JXLS | `XLSX`, `PDF`, `PDFA` *(+ `pdfUa`)* | Preserva estilos/fórmulas, listas `jx:each`, múltiplas abas `multisheet` e exportação PDF via LibreOffice |
| **OpenDocument Calc (`.ods`)** | OpenDocument XML + FreeMarker | `ODS`, `PDF`, `PDFA` *(+ `pdfUa`)* | Planilha aberta ISO/IEC 26300 (LibreOffice Calc / e-PING) com repetição de linhas e abas |
| **HTML (`.html`)** | FreeMarker + Gotenberg Chromium | `HTML`, `PDF`, `PDFA` *(+ `pdfUa`)* | E-mails (auto-escape XSS) e geração de PDFs/certidões fiéis a CSS/Flex/Grid via Chromium |
| **XML (`.xml`)** | FreeMarker | `XML` | Integrações entre serviços (NF-e, eSocial, SOAP), com auto-escape XML válido e charset/CRLF configurável |
| **JSON (`.json`)** | FreeMarker + Jackson 3 | `JSON` | Portais de Dados Abertos e integrações REST, com validação sintática JSON automática na saída |
| **CSV (`.csv`)** | FreeMarker | `CSV` | Exportação tabular com suporte a `UTF_8_BOM` (Excel), `ISO_8859_1`, `WINDOWS_1252` e `CRLF` |
| **TXT (`.txt`)** | FreeMarker | `TXT` | Relatórios simples, mensagens e arquivos posicionais (CNAB/SPED) com encoding e `CRLF` configuráveis |

---

## Como Executar

### Opção 1 — Stack Completa com Docker Compose (Recomendado para testar tudo)

Requer apenas **Docker** e **Docker Compose**:

```bash
docker compose up --build
```

Para rodar em segundo plano:

```bash
docker compose up -d --build
```

Para parar os containers (ou remover também o volume do MongoDB com `-v`):

```bash
docker compose down
# ou limpando os dados do MongoDB:
docker compose down -v
```

> **Variáveis opcionais:** você pode customizar portas e credenciais via variáveis de ambiente (`WEB_PORT`, `API_PORT`, `MONGO_PORT`, `GOTENBERG_PORT`, `MONGO_USER`, `MONGO_PASSWORD`, `MONGO_DB`, `SWAGGER_ENABLED`, `WEB_BUILD_CONFIG`). Por padrão, o frontend fica em `http://localhost:4200` e a API em `http://localhost:8080`.

---

### Opção 2 — Execução Local para Desenvolvimento

#### Pré-requisitos
- **Java JDK 26**
- **Node.js `^22.22.3` ou `^24.15.0`+** e **npm 10+**
- **Docker & Docker Compose** (para MongoDB e Gotenberg)

#### 1. Subindo a API (`rss-doc-generator-api`)

```bash
cd rss-doc-generator-api
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

No Windows (PowerShell):

```powershell
cd rss-doc-generator-api
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=local'
```

> Com o perfil `local`, o `spring-boot-docker-compose` sobe automaticamente o **MongoDB** e o **Gotenberg**. Se preferir subir apenas a infraestrutura manualmente pela raiz, rode `docker compose up -d mongodb gotenberg`.

#### 2. Subindo o Frontend (`rss-doc-generator-web`)

Em outro terminal:

```bash
cd rss-doc-generator-web
npm install
npm start
```

---

## Ambientes Configurados

Os dois projetos compartilham os mesmos 5 perfis de ambiente:

| Ambiente | API (`SPRING_PROFILES_ACTIVE`) | Web (`--configuration=...`) | Uso |
| :--- | :--- | :--- | :--- |
| **`local`** | `application-local.yaml` | `environment.local.ts` | Desenvolvimento na máquina local (`localhost:8080` / `localhost:4200`) |
| **`dev`** | `application-dev.yaml` | `environment.dev.ts` | Ambiente compartilhado de desenvolvimento (`/api/v1`) |
| **`hml`** | `application-hml.yaml` | `environment.hml.ts` | Ambiente de homologação (`/api/v1`) |
| **`test`** | `application-test.yaml` | `environment.test.ts` | Execução de testes automatizados (JUnit / Vitest) |
| **`prod`** | `application-prod.yaml` | `environment.prod.ts` | Produção otimizada (Swagger desabilitado por padrão) |

---

## Comandos Úteis de Qualidade & Testes

### Backend (`rss-doc-generator-api`)
```bash
cd rss-doc-generator-api
./mvnw test               # Executa testes + gera relatórios HTML (Surefire e JaCoCo)
./mvnw test -Popen-reports # Executa testes e abre os relatórios HTML no navegador padrão
./mvnw package -DskipTests
```
- **Relatório HTML de Testes:** `rss-doc-generator-api/target/reports/surefire-report.html`
- **Relatório HTML de Cobertura (JaCoCo):** `rss-doc-generator-api/target/site/jacoco/index.html`

### Frontend (`rss-doc-generator-web`)
```bash
cd rss-doc-generator-web
npm run lint              # ESLint 10 (TS + HTML + Acessibilidade) + Stylelint 18 (SCSS)
npm run format:check      # Verifica formatação Prettier
npm run test:ci           # Executa testes no Vitest + gera relatórios HTML (Cobertura V8 + Vitest + JUnit)
npm run test:report       # Executa testes e abre o relatório HTML de cobertura no navegador padrão
npm run build             # Build de produção (ou build:dev / build:hml / build:local)
```
- **Relatório HTML de Cobertura (V8):** `rss-doc-generator-web/coverage/rss-doc-generator-web/index.html`
- **Relatório HTML de Testes (Vitest):** `rss-doc-generator-web/reports/vitest/index.html` *(preview via `npm run test:report:vitest`)*

---

## URLs Úteis

| Serviço | URL |
| :--- | :--- |
| **Aplicação Web (Angular)** | `http://localhost:4200` |
| **API Base** | `http://localhost:8080/api/v1` |
| **Swagger UI** | `http://localhost:8080/swagger-ui.html` |
| **OpenAPI Docs (JSON)** | `http://localhost:8080/v3/api-docs` |
| **Actuator Health (MongoDB + Gotenberg)** | `http://localhost:8080/actuator/health` |

---

## Documentação Detalhada

- [Documentação completa de `rss-doc-generator-api`](./rss-doc-generator-api/README.pt-br.md) — detalhamento dos **18 endpoints**, payloads de exemplo, arquitetura hexagonal e regras de templates.
- [Documentação completa de `rss-doc-generator-web`](./rss-doc-generator-web/README.pt-br.md) — telas, tema Material 3 claro/escuro, componentes encapsulados (`shared/buttons`, `shared/inputs`), Signal Forms, lint e testes.

<div align="center">
  <hr>
  <p>Desenvolvido com 💻 e ☕ por <strong>Rodrigo S. Santos</strong></p>
  <img src="https://img.shields.io/badge/Local-Imbé%2C%20RS-blue?style=flat-square&logo=googlemaps&logoColor=white" alt="Local">
  <a href="mailto:rodrigoss.br%40gmail.com" target="_blank">
    <img src="https://img.shields.io/badge/Email-rodrigoss.br%40gmail.com-green?style=flat-square&logo=gmail&logoColor=white" alt="Email">
  </a>
  <a href="./LICENSE">
    <img src="https://img.shields.io/badge/Licen%C3%A7a-MIT-yellow?style=flat-square&logo=opensourceinitiative&logoColor=white" alt="Licença: MIT">
  </a>
  <p>© 2026 Todos os direitos reservados.</p>
</div>
