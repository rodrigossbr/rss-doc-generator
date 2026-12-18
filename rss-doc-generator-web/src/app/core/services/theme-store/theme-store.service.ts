import { DOCUMENT } from '@angular/common';
import { Injectable, effect, inject } from '@angular/core';
import { StateStoreService } from '@rssbr/state-store';
import { ThemeMode, ThemeState } from '@core/models';

const DARK_THEME_CLASS = 'dark-theme';

@Injectable({ providedIn: 'root' })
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

    effect(() => {
      const currentMode = this.mode();
      const rootEl = this.document.documentElement;
      rootEl.classList.toggle(DARK_THEME_CLASS, currentMode === 'dark');
      rootEl.style.colorScheme = currentMode;
    });
  }

  public override initialState(): ThemeState {
    return { mode: 'light' };
  }

  public toggle(): void {
    const nextMode: ThemeMode = this.isDark() ? 'light' : 'dark';
    this.setMode(nextMode);
  }

  public setMode(mode: ThemeMode): void {
    this.updatePartialState({ mode });
  }
}
