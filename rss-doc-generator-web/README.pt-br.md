<div align="center">
  <img src="./public/img/logo-with-name.png" alt="RSS Doc Generator" width="220" />
  <h1>RSS Document Generator — Web</h1>
  <p><strong>Interface web em Angular + Angular Material para gestão de templates, geração dinâmica de documentos, histórico, logs de auditoria e exemplos de sintaxe</strong></p>

  <p><a href="./README.md">Read in English</a></p>

  [![Version](https://img.shields.io/badge/Vers%C3%A3o-1.0.0-brightgreen?style=flat-square)](../CHANGELOG.md)
  [![Demo Online](https://img.shields.io/badge/Demo%20Online-GitHub%20Pages-005cbb?style=flat-square&logo=githubpages)](https://rodrigossbr.github.io/rss-doc-generator/?lang=pt)
  [![Angular](https://img.shields.io/badge/Angular-22.3.3-DD0031?style=flat-square&logo=angular)](https://angular.dev/)
  [![Angular Material](https://img.shields.io/badge/Angular%20Material-22.3.3%20(M3)-3F51B5?style=flat-square&logo=angular)](https://material.angular.dev/)
  [![TypeScript](https://img.shields.io/badge/TypeScript-6.0-3178C6?style=flat-square&logo=typescript)](https://www.typescriptlang.org/)
  [![Vitest](https://img.shields.io/badge/Vitest-4-6E9F18?style=flat-square&logo=vitest)](https://vitest.dev/)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](../LICENSE)
</div>

---

Frontend oficial do **RSS Document Generator**, integrado a todos os endpoints REST do [`rss-doc-generator-api`](../rss-doc-generator-api/README.pt-br.md).

> [!TIP]
> **Demo Online:** acesse a interface publicada em **[rodrigossbr.github.io/rss-doc-generator](https://rodrigossbr.github.io/rss-doc-generator/?lang=pt)** (conectada à API demo no Google Cloud Run; a primeira requisição após inatividade pode levar alguns segundos para acordar).

---

## Stack & Tecnologias

| Camada / Finalidade | Tecnologia | Versão |
| :--- | :--- | :--- |
| **Framework** | Angular (Standalone + Signals + Zoneless + Signal Forms + `rxResource` + `linkedSignal`) | 22.3.3 |
| **UI & Design System** | Angular Material (Material Design 3, paleta oficial claro/escuro) + CDK | 22.3.3 |
| **Estado Persistente** | `@rssbr/state-store` (preferência de tema no `localStorage` com `syncTabs`) | 2.0.0 |
| **Linguagem** | TypeScript | 6.0 |
| **Estilização** | SCSS (tokens `--mat-sys-*` do Angular Material M3) | — |
| **Comunicação HTTP** | `HttpClient` com streaming binário (`Blob`) e parsing de `ProblemDetail` | 22.3.3 |
| **Testes Unitários** | Vitest (`@angular/build:unit-test`) | 4.0 |
| **Lint & Qualidade** | ESLint 10 (`angular-eslint` + `typescript-eslint` strict type-checked) + Stylelint 18 (SCSS) + Prettier 3 | 10 / 22.8 / 18 |
| **Build & Bundler** | Angular CLI / esbuild (`@angular/build:application`) | 22.3.1 |

---

## Funcionalidades

- **Tema Escuro (padrão) / Claro (Material Design 3)**:
  - Inicia no tema escuro por padrão com alternância instantânea pela barra superior usando 100% da paleta oficial do Angular Material M3 (`--mat-sys-*`), persistida no `localStorage` e sincronizada entre abas com `@rssbr/state-store`.
- **Início (`/home`)**:
  - Visão geral da plataforma com logo oficial, resumo do fluxo em 3 passos, matriz visual dos 8 formatos suportados (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `CSV`, `TXT`) e atalhos rápidos para cada módulo.
- **Templates (`/templates`)**:
  - Listagem paginada com filtro por tipo (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `CSV`, `TXT`) e busca textual.
  - Upload de novo template e edição de metadados/substituição de arquivo via diálogo Material.
  - Exibição automática das variáveis extraídas pela API (texto, imagem, lista/tabela, bloco condicional).
  - Download do arquivo original, atalho direto para geração e exclusão com confirmação.
- **Gerar Documento (`/generate`)**:
  - Seleção do template (ou abertura direta por código via query param `?code=...`).
  - Seleção dinâmica do formato de saída suportado pelo template (ex.: `DOCX`/`ODT`/`XLSX`/`ODS`/`HTML` → nativo, `PDF` ou `PDF/A-2b`).
  - Opções contextuais via Signal Forms: toggle de **acessibilidade PDF/UA (ISO 14289)** ao gerar `PDF`/`PDF/A`, e seletores de **codificação (`charset`)** e **quebra de linha (`LF`/`CRLF`)** para formatos textuais (`HTML`, `XML`, `CSV`, `TXT`).
  - Carregamento automático do JSON de exemplo (`/example-payload`), validação e formatação de JSON.
  - Auxiliar integrado para converter imagens locais em Data URI Base64 direto para a área de transferência (exibido automaticamente para formatos com suporte a imagens: `DOCX`, `ODT`, `XLSX`, `ODS` e `HTML`).
  - Opção **"Armazenar cópia no histórico"** (`storeCopy`) com aviso dinâmico exibindo a política ativa de remoção configurada na API e download em streaming respeitando `Content-Disposition`.
- **Histórico (`/history`)**:
  - Consulta paginada das cópias geradas e salvas no MongoDB/GridFS com filtro por código do template e banner da política ativa de retenção/remoção.
  - Visualização do payload JSON usado na geração (auditoria), novo download em streaming e exclusão.
- **Logs de Auditoria (`/logs`)**:
  - Trilha paginada de eventos de templates (`TEMPLATE_CREATED`, `TEMPLATE_UPDATED`, `TEMPLATE_DELETED`) e gerações de documentos (`DOCUMENT_GENERATED` com ou sem `storeCopy`, e `DOCUMENT_GENERATION_FAILED`), com filtros por evento, status e código do template, banner de retenção dos logs e cópia rápida do `requestId`.
- **Exemplos & Sintaxe (`/examples`)**:
  - Guia interativo em abas para os 8 tipos de template suportados (`DOCX`, `ODT`, `XLSX`, `ODS`, `HTML`, `XML`, `CSV`, `TXT`), exibindo regras de sintaxe, conteúdo de exemplo, payload JSON pronto para cópia e download direto do arquivo de exemplo.

---

## Pré-requisitos

- **Node.js `^22.22.3` ou `^24.15.0`+** e **npm 10+**
- Backend [`rss-doc-generator-api`](../rss-doc-generator-api/README.pt-br.md) rodando em `http://localhost:8080` (para ambiente local)

---

## Como Executar

### 1. Instalar dependências

```bash
cd rss-doc-generator-web
npm install
```

### 2. Iniciar o servidor de desenvolvimento

```bash
npm start
```

A aplicação ficará disponível em `http://localhost:4200` usando o perfil `local`, apontando para `http://localhost:8080/api/v1` (configurado em [`src/environments/environment.local.ts`](./src/environments/environment.local.ts)).

### 3. Build por ambiente (`local`, `dev`, `hml`, `test`, `prod`)

```bash
npm run build        # Build padrão (prod)
npm run build:dev    # Build para ambiente dev
npm run build:hml    # Build para ambiente hml
npm run build:test   # Build para ambiente test
npm run build:local  # Build para ambiente local
```

Os artefatos otimizados são gerados em `dist/rss-doc-generator-web/browser`. Em `dev`, `hml` e `prod`, a URL padrão da API é `/api/v1`, ideal para servir atrás de um proxy reverso (Nginx, Traefik, API Gateway).

### 4. Testes unitários & Relatórios

```bash
npm test                   # Modo interativo (watch)
npm run test:ci            # Executa 1x e gera relatórios HTML de cobertura, Vitest HTML, LCOV e JUnit XML
npm run test:report        # Executa os testes e abre automaticamente o relatório de cobertura no navegador
npm run test:report:open   # Abre imediatamente o relatório HTML de cobertura já gerado no navegador
npm run test:report:vitest # Abre o painel interativo do Vitest (testes + cobertura) no navegador via HTTP
```

Relatórios gerados automaticamente:
- **Cobertura HTML (V8):** `coverage/rss-doc-generator-web/index.html` (e `lcov.info` para CI/SonarQube)
- **Execução de Testes HTML (Vitest):** `reports/vitest/index.html` (e `reports/junit.xml`)

### 5. Lint e Formatação

```bash
npm run lint           # ESLint (TS + Templates HTML + Acessibilidade) + Stylelint (SCSS)
npm run lint:fix       # Corrige automaticamente apontamentos suportados
npm run format:check   # Verifica formatação Prettier
npm run format         # Formata TS, HTML, SCSS e JSON com Prettier
```

### 6. Docker (Nginx + Proxy `/api/`)

```bash
docker build -t rss-doc-generator-web --build-arg BUILD_CONFIG=prod .
docker run -p 4200:80 rss-doc-generator-web
```

---

## Estrutura de Pastas

```text
src/
├── environments/
│   ├── environment.default.ts         # Defaults comuns tipados com AppEnvironment
│   ├── environment.ts                 # Base substituída via fileReplacements
│   ├── environment.local.ts           # Ambiente local (http://localhost:8080/api/v1)
│   ├── environment.dev.ts             # Ambiente de desenvolvimento (/api/v1)
│   ├── environment.hml.ts             # Ambiente de homologação (/api/v1)
│   ├── environment.test.ts            # Ambiente de testes automatizados
│   └── environment.prod.ts            # Ambiente de produção (/api/v1, swaggerUrl: null)
└── app/
    ├── core/
    │   ├── index.ts                   # Barrel export de core (i18n, models, services, utils)
    │   ├── i18n/                      # PtBrMatPaginatorIntl (paginador Material em PT-BR)
    │   ├── models/                    # 1 arquivo por interface/tipo + index.ts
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
    │   ├── index.ts                   # Barrel export de componentes compartilhados
    │   ├── buttons/
    │   │   ├── index.ts
    │   │   ├── models/                # ButtonColor e ButtonAppearance
    │   │   ├── action-button/         # Botão reutilizável (text, color, tooltip, icon, appearance, loading) + spec
    │   │   └── icon-button/           # Botão de ícone reutilizável (icon, color, tooltip, ariaLabel) + spec
    │   ├── inputs/
    │   │   ├── index.ts
    │   │   ├── models/                # SelectOption<T>
    │   │   ├── text-input/            # FormValueControl<string> com erros automáticos + spec
    │   │   ├── textarea-input/        # FormValueControl<string> multilinha + spec
    │   │   ├── select-input/          # FormValueControl<T> tipado + spec
    │   │   ├── toggle-input/          # FormCheckboxControl (MatSlideToggle) + spec
    │   │   └── search-input/          # FormValueControl<string> de busca com botão limpar + spec
    │   └── components/
    │       ├── confirm-dialog/        # Diálogo Material de confirmação + spec
    │       ├── empty-state/           # Estado vazio reutilizável com slot de ação + spec
    │       ├── retention-notice/      # Aviso dinâmico da política de retenção e remoção + spec
    │       └── type-badge/            # Badge colorido por formato de documento + spec
    ├── features/
    │   ├── home/
    │   │   └── home-page/             # Visão geral da plataforma, fluxo, formatos suportados e atalhos + spec
    │   ├── templates/
    │   │   ├── templates-page/        # Listagem, filtros, variáveis e ações + spec
    │   │   └── template-dialog/       # Modal de upload/edição de template + spec
    │   ├── generator/
    │   │   └── generator-page/        # Geração dinâmica, JSON de exemplo e Base64 + spec
    │   ├── history/
    │   │   ├── history-page/          # Histórico paginado de documentos + spec
    │   │   └── audit-data-dialog/     # Modal de auditoria (inputData) + spec
    │   ├── audit-logs/
    │   │   └── audit-logs-page/       # Logs de auditoria paginados com filtros e cópia de requestId + spec
    │   └── examples/
    │       └── examples-page/         # Guia interativo de sintaxe e download de exemplos + spec
    ├── app.ts / app.html / app.scss   # Shell responsivo (MatSidenav + MatToolbar + toggle de tema)
    ├── app.routes.ts                  # Rotas lazy-loaded
    └── app.config.ts                  # Providers (Router, HttpClient, StateStoreConfig, locale pt-BR)
```

<div align="center">
  <hr>
  <p>Desenvolvido com 💻 e ☕ por <strong>Rodrigo S. Santos</strong></p>
  <img src="https://img.shields.io/badge/Local-Imbé%2C%20RS-blue?style=flat-square&logo=googlemaps&logoColor=white" alt="Local">
  <a href="mailto:rodrigoss.br%40gmail.com" target="_blank">
    <img src="https://img.shields.io/badge/Email-rodrigoss.br%40gmail.com-green?style=flat-square&logo=gmail&logoColor=white" alt="Email">
  </a>
  <a href="../LICENSE">
    <img src="https://img.shields.io/badge/Licen%C3%A7a-MIT-yellow?style=flat-square&logo=opensourceinitiative&logoColor=white" alt="Licença: MIT">
  </a>
  <p>© 2026 Todos os direitos reservados.</p>
</div>
