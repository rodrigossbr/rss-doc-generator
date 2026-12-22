# AGENTS.md — rss-doc-generator-web

Stack: Angular 22, Angular Material M3, TypeScript 6 (strict), SCSS, Vitest, `@rssbr/state-store`.

## Angular v22+ Rules
- Standalone only; omit `standalone: true` (v20+ default) and omit `changeDetection: ChangeDetectionStrategy.OnPush` (v22+ default).
- Signals first: `signal()`, `computed()`, `linkedSignal()`, `input()`, `output()`, `model()`; update via `set()`/`update()` (no mutation); always invoke signals in templates/reactive contexts.
- DI/Services: use `inject()`; prefer `@Service` over `@Injectable({ providedIn: 'root' })` for new singletons.
- Templates: `@if`/`@for`/`@switch`, self-closing tags, `class`/`style` bindings (no `ngClass`/`ngStyle`), `NgOptimizedImage` for static non-base64 images, `async` pipe (no negated async), no `CommonModule`, no globals like `new Date()`.
- Host & Forms: use decorator `host` object (no `@HostBinding`/`@HostListener`); prefer Signal Forms (`@angular/forms/signals`), else Reactive Forms; lazy-load feature routes; implement lifecycle interfaces without empty hooks.
- A11y: WCAG AA (keyboard, focus, contrast, ARIA) and pass Angular ESLint template accessibility rules.
- Use the `angular-cli` MCP (`search_documentation`, `find_examples`, `get_best_practices`) on demand instead of guessing APIs.

## Project Conventions (ESLint / Stylelint Enforced)
- External `.html` and `.scss` files required (inline templates/styles forbidden); one folder per component, service, or util.
- Strict TS: no `any` (use `unknown`), no `!`, `interface` over `type`, explicit return types (except `.spec.ts`), explicit member accessibility (no `public` on constructors), strict `member-ordering`, no `export function` (use static class/service), `curly`, `===`, no `console.log`.
- Selectors: components `app-*` (element, kebab-case); directives `app*` (attribute, camelCase).
- Styling/State: use Material M3 `--mat-sys-*` tokens only (no hardcoded colors); persist client state via `@rssbr/state-store`.
- Validate after edits: `npm run lint && npm run format:check && npm run test:ci`.
