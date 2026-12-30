import { isDevMode } from '@angular/core';
import { RssI18nTranslateConfig } from '@rssbr/i18n-translate';
import DocGenEnDictionary from './en.i18n';
import DocGenPtDictionary from './pt.i18n';

export const DOC_GEN_I18N_CONFIG: Partial<RssI18nTranslateConfig> = {
  defaultLang: 'pt',
  fallbackLang: 'en',
  supportedLangs: ['pt', 'en'],
  storage: 'local',
  storageKey: 'rss-doc-generator:lang',
  syncTabs: true,
  urlParam: 'lang',
  detectBrowserLang: true,
  updateDocumentLang: true,
  htmlLangMap: { pt: 'pt-BR', en: 'en' },
  integrityCheck: isDevMode() ? 'error' : 'warn',
  dictionaries: {
    pt: DocGenPtDictionary,
    en: DocGenEnDictionary,
  },
};
