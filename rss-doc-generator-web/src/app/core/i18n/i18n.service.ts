import { DOCUMENT } from '@angular/common';
import { computed, effect, inject, Injectable } from '@angular/core';
import { StateStoreService } from '@rssbr/state-store';
import { AppLang, DOC_GEN_DICTIONARY, DocGenDictionary } from './i18n.dictionary';

export interface DocGenI18nState {
  lang: AppLang;
}

function parseLangParam(raw: string | null): AppLang | null {
  if (!raw) {
    return null;
  }
  const normalized = raw.trim().toLowerCase();
  if (normalized === 'pt' || normalized.startsWith('pt-') || normalized.startsWith('pt_')) {
    return 'pt';
  }
  if (normalized === 'en' || normalized.startsWith('en-') || normalized.startsWith('en_')) {
    return 'en';
  }
  return null;
}

function detectUrlLang(doc: Document): AppLang | null {
  const search = doc.defaultView?.location.search ?? '';
  if (!search) {
    return null;
  }
  return parseLangParam(new URLSearchParams(search).get('lang'));
}

function detectBrowserLang(): AppLang {
  if (typeof navigator === 'undefined') {
    return 'pt';
  }
  const browserLang = (navigator.language || '').toLowerCase();
  return browserLang.startsWith('pt') ? 'pt' : 'en';
}

@Injectable({
  providedIn: 'root',
})
export class I18nService extends StateStoreService<DocGenI18nState> {
  public readonly lang = computed<AppLang>(() => this.state().lang);
  public readonly isPt = computed<boolean>(() => this.lang() === 'pt');
  public readonly t = computed<DocGenDictionary>(() => DOC_GEN_DICTIONARY[this.lang()]);

  private readonly document = inject(DOCUMENT);

  constructor() {
    super('rss-doc-generator', 'lang', {
      storage: 'local',
      ttlMs: null,
      syncTabs: true,
    });

    // Explicit `?lang=en` or `?lang=pt` from README links takes top priority over cached preference
    const urlLang = detectUrlLang(this.document);
    if (urlLang !== null && urlLang !== this.state().lang) {
      this.updatePartialState({ lang: urlLang });
    }

    effect(() => {
      this.document.documentElement.lang = this.lang() === 'pt' ? 'pt-BR' : 'en';
    });
  }

  public override initialState(): DocGenI18nState {
    return { lang: detectBrowserLang() };
  }

  public setLang(lang: AppLang): void {
    this.updatePartialState({ lang });
    this.syncUrlLangParam(lang);
  }

  public toggleLang(): void {
    this.setLang(this.isPt() ? 'en' : 'pt');
  }

  private syncUrlLangParam(lang: AppLang): void {
    const win = this.document.defaultView;
    if (!win) {
      return;
    }
    const url = new URL(win.location.href);
    if (url.searchParams.has('lang')) {
      url.searchParams.set('lang', lang);
      win.history.replaceState(win.history.state, '', url.toString());
    }
  }
}
