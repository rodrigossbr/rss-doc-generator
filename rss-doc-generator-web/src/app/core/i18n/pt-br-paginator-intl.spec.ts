import { TestBed } from '@angular/core/testing';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from './doc-gen-i18n.config';
import { PtBrMatPaginatorIntl } from './pt-br-paginator-intl';

describe('PtBrMatPaginatorIntl', () => {
  let intl: PtBrMatPaginatorIntl;
  let i18n: RssI18nTranslateService;

  beforeEach(async () => {
    localStorage.removeItem('rss-doc-generator:lang');
    TestBed.configureTestingModule({
      providers: [provideRssI18nTranslate(DOC_GEN_I18N_CONFIG), PtBrMatPaginatorIntl],
    });
    i18n = TestBed.inject(RssI18nTranslateService);
    await i18n.setLang('pt');
    intl = TestBed.inject(PtBrMatPaginatorIntl);
    TestBed.tick();
  });

  it('should define Portuguese labels and react to English toggle', async () => {
    expect(intl.itemsPerPageLabel).toBe('Itens por página:');
    expect(intl.nextPageLabel).toBe('Próxima página');
    expect(intl.previousPageLabel).toBe('Página anterior');
    expect(intl.firstPageLabel).toBe('Primeira página');
    expect(intl.lastPageLabel).toBe('Última página');

    await i18n.setLang('en');
    TestBed.tick();

    expect(intl.itemsPerPageLabel).toBe('Items per page:');
    expect(intl.nextPageLabel).toBe('Next page');
    expect(intl.getRangeLabel(0, 10, 25)).toBe('1 – 10 of 25');
  });

  it('should format range label properly', () => {
    expect(intl.getRangeLabel(0, 10, 0)).toBe('0 de 0');
    expect(intl.getRangeLabel(0, 0, 10)).toBe('0 de 10');
    expect(intl.getRangeLabel(0, 10, 25)).toBe('1 – 10 de 25');
    expect(intl.getRangeLabel(2, 10, 25)).toBe('21 – 25 de 25');
    expect(intl.getRangeLabel(5, 10, 25)).toBe('51 – 60 de 25');
  });
});
