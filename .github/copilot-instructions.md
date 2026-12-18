# GitHub Copilot Instructions — rss-doc-generator

Follow `AGENTS.md` at the repository root and module-specific instructions:

- **Frontend (`rss-doc-generator-web/`)**: follow `rss-doc-generator-web/AGENTS.md` and `.github/instructions/angular-web.instructions.md`.
  - Angular v22+ standalone components without `standalone: true` and without explicit `changeDetection: ChangeDetectionStrategy.OnPush`.
  - Always use external `.html` and `.scss` files (inline templates/styles are forbidden by ESLint).
  - Follow strict TypeScript ESLint rules (explicit member accessibility except constructors, strict `member-ordering`, explicit return types, `interface` over `type`, no `!`, no `any`, no exported standalone functions).
  - Style exclusively with Angular Material M3 tokens (`--mat-sys-*`) and persist client state with `@rssbr/state-store`.
  - Validate frontend changes with `npm run lint`, `npm run format:check`, and `npm run test:ci` inside `rss-doc-generator-web/`.
- **Backend (`rss-doc-generator-api/`)**: follow hexagonal architecture (`domain`, `application`, `adapters`) and validate changes with `./mvnw verify` inside `rss-doc-generator-api/`.
