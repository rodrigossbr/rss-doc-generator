# AGENTS.md — rss-doc-generator-web

You are an expert in TypeScript, Angular v22+, Angular Material (M3), and scalable web application development. Follow the project conventions and official Angular best practices below when reading, generating, or modifying code in this project.

## Project Overview

**RSS Doc Generator Web** is the Angular frontend for the RSS Doc Generator platform (template management, dynamic document generation, examples guide, and generation history/audit). Built with **Angular 22**, **Angular Material (M3)**, **TypeScript 6**, **SCSS**, **Vitest**, and **@rssbr/state-store**.

### Architecture

```text
src/app/
├── core/
│   ├── i18n/              # Custom PT-BR Material PaginatorIntl
│   ├── models/            # Domain interfaces and API DTOs (one file per model, barrel index.ts)
│   ├── services/          # API clients (template-api, document-api, template-example-api) and theme-store
│   └── utils/             # Static utility classes (error, file-download)
├── features/
│   ├── examples/          # Template examples guide page
│   ├── generator/         # Document generation page
│   ├── history/           # Generation audit history page and data dialog
│   └── templates/         # Template CRUD page and upload/edit dialog
└── shared/
    ├── buttons/           # Reusable buttons (action-button, icon-button)
    ├── components/        # Reusable UI components (confirm-dialog, empty-state, type-badge)
    └── inputs/            # Reusable form inputs (search, select, text, textarea, toggle)
```

### Project-Specific Conventions (Enforced by ESLint & Stylelint)

- **Always use external template (`.html`) and style (`.scss`) files** — inline templates and inline styles are **forbidden** (`@angular-eslint/component-max-inline-declarations: { template: 0, styles: 0 }`).
- **One folder per component, service, or utility class**.
- **Strict TypeScript ESLint rules**:
  - Explicit member accessibility (`public`, `protected`, `private`), except constructors (`no-public`).
  - Strict `member-ordering` (signatures → static fields → decorated fields → instance fields → constructors → static getters/setters → instance getters/setters → static methods → instance methods).
  - Explicit function return types (`@typescript-eslint/explicit-function-return-type`) outside `.spec.ts`.
  - Prefer `interface` over `type` for object definitions (`@typescript-eslint/consistent-type-definitions`).
  - No non-null assertions (`!`).
  - Do NOT export standalone functions (`export function ...`); encapsulate utilities in a static class or Angular service.
  - Always use `curly` braces and `===` / `!==`; avoid `console.log` (only `console.warn` / `console.error`).
- **Selectors**:
  - Components: element selector, prefix `app`, `kebab-case`.
  - Directives: attribute selector, prefix `app`, `camelCase`.
- **Theming & Styling**:
  - Use **Angular Material M3 palette tokens (`--mat-sys-*`)** for all colors, surfaces, borders, and states so light and dark themes work seamlessly. Do not hardcode hex/rgb colors.
  - Theme state is persisted via `@rssbr/state-store` (`ThemeStoreService`).
  - Styles must pass `stylelint` (`stylelint-config-standard-scss`).
- **Tests**: Vitest (`npm run test:ci`) with high coverage expectations.

### Commands

```bash
npm run start:local       # Dev server targeting local API
npm run build             # Production build
npm run lint              # ESLint (ng lint) + Stylelint
npm run format:check      # Prettier check
npm run test:ci           # Vitest single run with coverage
```

Always run `npm run lint`, `npm run format:check`, and `npm run test:ci` after making code changes.

---

## TypeScript Best Practices

- Use strict type checking (`strictTypeChecked` and `stylisticTypeChecked`).
- Avoid `any`; use `unknown` when type is uncertain.
- Prefer `interface` for object shapes and explicit return types on functions/methods.

## Angular Best Practices (v22+)

- Always use standalone components over `NgModules`.
- Do NOT set `standalone: true` inside Angular decorators (default in Angular v20+).
- Do NOT set `changeDetection: ChangeDetectionStrategy.OnPush` explicitly (`OnPush` is the default in Angular v22+).
- Use signals for reactive state (`signal`, `computed`, `linkedSignal`), `input()`, `output()`, and `model()` instead of decorators.
- Do NOT leave signals uncalled in templates/expressions, and keep reactive contexts reading signals properly.
- Keep state transformations pure and predictable; use `set()` or `update()` instead of mutating signals.
- Implement lazy loading for feature routes.
- Do NOT use `@HostBinding` or `@HostListener`; declare host bindings in the `host` object of `@Component` or `@Directive`.
- Use `NgOptimizedImage` for static images (not for inline base64 images).
- Prefer Signal Forms (`@angular/forms/signals`) for new forms; otherwise use Reactive Forms over Template-driven Forms.
- Use `class` and `style` bindings instead of `ngClass` and `ngStyle`.
- Do NOT import `CommonModule`; import only the directives and pipes used in the template.
- Keep external template and style paths relative to the component TypeScript file.
- Use native control flow (`@if`, `@for`, `@switch`), self-closing tags for empty elements, and `async` pipe for observables (no negated async expressions).
- Do not assume browser globals like `new Date()` are available inside templates.
- Design services around a single responsibility and use `inject()` instead of constructor injection.
- Prefer the `@Service` decorator over `@Injectable({ providedIn: 'root' })` for new singleton services (Angular v22+).
- Implement explicit lifecycle interfaces (e.g., `OnInit`, `OnDestroy`) and avoid empty lifecycle methods.

## Accessibility Requirements

- Follow WCAG AA minimums, including focus management, color contrast, keyboard navigation, and ARIA attributes.
- Ensure all templates pass Angular ESLint template accessibility rules.
