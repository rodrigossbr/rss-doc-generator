# JetBrains AI Rules — rss-doc-generator

Follow `AGENTS.md` at the repository root and `rss-doc-generator-web/AGENTS.md` when editing the Angular frontend.

## Frontend Key Rules (`rss-doc-generator-web/`, Angular v22+)

- Always keep component logic in `.ts`, template in `.html`, and styles in `.scss` (inline templates and styles are forbidden by ESLint).
- Follow strict TypeScript rules: explicit member accessibility (no `public` on constructors), strict `member-ordering`, explicit return types, `interface` over `type`, no non-null assertions (`!`), no `any`, and no exported standalone functions (`export function`).
- Use standalone components without `standalone: true` and without explicit `changeDetection: ChangeDetectionStrategy.OnPush` (defaults in v20+ / v22+).
- Use signals (`signal`, `computed`, `linkedSignal`), `input()`, `output()`, `model()`, and `inject()`.
- Put host bindings in the decorator `host` object (no `@HostBinding` / `@HostListener`).
- Prefer `@Service` over `@Injectable({ providedIn: 'root' })` for new singleton services.
- Use native control flow (`@if`, `@for`, `@switch`), self-closing tags, and `class`/`style` bindings instead of `ngClass`/`ngStyle` and `CommonModule`.
- Prefer Signal Forms (`@angular/forms/signals`) for new forms, otherwise Reactive Forms.
- Use Angular Material M3 palette tokens (`--mat-sys-*`) for all colors/surfaces and `@rssbr/state-store` for persisted state.
- Validate frontend changes with `npm run lint`, `npm run format:check`, and `npm run test:ci` inside `rss-doc-generator-web/`.
