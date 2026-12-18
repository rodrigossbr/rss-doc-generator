# GitHub Copilot Instructions — rss-doc-generator-web

Follow the full workspace architecture, scripts, and ESLint/Stylelint conventions in `AGENTS.md` at the `rss-doc-generator-web` root.

## Core Guidelines (Angular v22+ & TypeScript)

- Always use external `.html` and `.scss` files for components (inline templates and styles are forbidden by ESLint).
- Follow strict TypeScript ESLint rules: explicit member accessibility (`public`/`protected`/`private`, no `public` on constructors), strict `member-ordering`, explicit return types, `interface` over `type`, no non-null assertions (`!`), no `any`, and no exported standalone functions (`export function`).
- Use standalone components without `standalone: true` (default in v20+) and without explicit `changeDetection: ChangeDetectionStrategy.OnPush` (default in v22+).
- Use signals (`signal`, `computed`, `linkedSignal`), `input()`, `output()`, `model()`, and `inject()`.
- Put host bindings in the decorator `host` object instead of `@HostBinding` / `@HostListener`.
- Prefer `@Service` over `@Injectable({ providedIn: 'root' })` for new singleton services.
- Prefer Signal Forms (`@angular/forms/signals`) for new forms, or Reactive Forms otherwise.
- Use native control flow (`@if`, `@for`, `@switch`), self-closing tags, and `class`/`style` bindings instead of `ngClass`/`ngStyle` and `CommonModule`.
- Style exclusively with Angular Material M3 tokens (`--mat-sys-*`) so light/dark themes remain consistent; persist client state with `@rssbr/state-store`.
- Follow WCAG AA accessibility and ensure `npm run lint`, `npm run format:check`, and `npm run test:ci` pass.
