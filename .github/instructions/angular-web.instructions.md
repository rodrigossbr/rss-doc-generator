---
applyTo: "rss-doc-generator-web/**/*.{ts,html,scss,css}"
---

# Angular Best Practices (v22+) — rss-doc-generator-web

Refer to `rss-doc-generator-web/AGENTS.md` for full frontend structure and validation commands (`npm run lint`, `npm run format:check`, `npm run test:ci`).

## TypeScript & Project ESLint Rules

- Use strict TypeScript; avoid `any` (use `unknown`), non-null assertions (`!`), and `console.log`.
- Require explicit member accessibility (`public`/`protected`/`private`, omit `public` on constructors), strict `member-ordering`, explicit function return types (except in `.spec.ts`), and `interface` over `type`.
- Do NOT export standalone functions (`export function`); encapsulate helpers in static utility classes or Angular services.
- Always use external template (`.html`) and style (`.scss`) files relative to the component TS file (inline templates/styles are forbidden).

## Angular (v22+)

- Use standalone components without `standalone: true` and without explicit `changeDetection: ChangeDetectionStrategy.OnPush` (defaults in v20+ / v22+).
- Selectors: components use element `app-*` (`kebab-case`); directives use attribute `app*` (`camelCase`).
- Use signals (`signal`, `computed`, `linkedSignal`) with `set()` / `update()`, plus `input()`, `output()`, and `model()`.
- Declare host bindings in the decorator `host` object instead of `@HostBinding` / `@HostListener`.
- Prefer `class` / `style` bindings over `ngClass` / `ngStyle`, and import only required directives/pipes instead of `CommonModule`.
- Use native control flow (`@if`, `@for`, `@switch`) and self-closing tags; avoid negated async expressions.
- Prefer Signal Forms (`@angular/forms/signals`) for new forms, otherwise Reactive Forms.
- Use `inject()` instead of constructor injection, and prefer `@Service` over `@Injectable({ providedIn: 'root' })` for new singleton services.
- Implement lifecycle interfaces (`OnInit`, `OnDestroy`) and omit empty lifecycle hooks.

## Styling & Accessibility

- Use Angular Material M3 CSS tokens (`--mat-sys-*`) for all theme colors/surfaces (no hardcoded palette colors) and keep SCSS compliant with Stylelint and Prettier.
- Meet WCAG AA minimums (focus management, keyboard navigation, contrast, ARIA attributes).
