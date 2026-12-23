import { DOCUMENT } from '@angular/common';
import { Service, effect, inject } from '@angular/core';
import { StateStoreService } from '@rssbr/state-store';
import { ThemeMode, ThemeState } from '@core/models';

const DARK_THEME_CLASS = 'dark-theme';
const LIGHT_THEME_CLASS = 'light-theme';

@Service()
export class ThemeStoreService extends StateStoreService<ThemeState> {
  public readonly mode = this.select((state) => state.mode);
  public readonly isDark = this.select((state) => state.mode === 'dark');

  private readonly document = inject(DOCUMENT);

  constructor() {
    super('rss-doc-generator', 'theme', {
      storage: 'local',
      ttlMs: null,
      syncTabs: true,
    });

    this.applyTheme(this.mode());

    effect(() => {
      this.applyTheme(this.mode());
    });
  }

  public override initialState(): ThemeState {
    return { mode: 'dark' };
  }

  public toggle(): void {
    const nextMode: ThemeMode = this.isDark() ? 'light' : 'dark';
    this.setMode(nextMode);
  }

  public setMode(mode: ThemeMode): void {
    this.updatePartialState({ mode });
    this.applyTheme(mode);
  }

  private applyTheme(mode: ThemeMode): void {
    const rootEl = this.document.documentElement;
    rootEl.classList.toggle(DARK_THEME_CLASS, mode === 'dark');
    rootEl.classList.toggle(LIGHT_THEME_CLASS, mode === 'light');
    rootEl.style.colorScheme = mode;
  }
}
