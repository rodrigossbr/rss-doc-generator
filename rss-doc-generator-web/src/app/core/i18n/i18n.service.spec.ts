import { TestBed } from '@angular/core/testing';
import { I18nService } from './i18n.service';

describe('I18nService', () => {
  const originalHref = window.location.href;

  beforeEach(() => {
    localStorage.clear();
    window.history.replaceState(null, '', '/');
  });

  afterEach(() => {
    localStorage.clear();
    window.history.replaceState(null, '', originalHref);
  });

  it('should toggle between PT and EN and update <html lang>', () => {
    const service = TestBed.inject(I18nService);
    service.setLang('pt');
    TestBed.tick();

    expect(service.isPt()).toBe(true);
    expect(document.documentElement.lang).toBe('pt-BR');
    expect(service.t().shell.nav.home).toBe('Início');

    service.toggleLang();
    TestBed.tick();

    expect(service.lang()).toBe('en');
    expect(document.documentElement.lang).toBe('en');
    expect(service.t().shell.nav.home).toBe('Home');
  });

  it('should prioritize ?lang=en over persisted PT preference and sync URL on toggle', () => {
    const first = TestBed.inject(I18nService);
    first.setLang('pt');
    TestBed.resetTestingModule();

    window.history.replaceState(null, '', '/?lang=en');
    const second = TestBed.inject(I18nService);
    TestBed.tick();

    expect(second.lang()).toBe('en');
    second.toggleLang();
    expect(second.lang()).toBe('pt');
    expect(window.location.search).toBe('?lang=pt');
  });

  it('should prioritize ?lang=pt-BR over persisted EN preference and ignore invalid values', () => {
    const first = TestBed.inject(I18nService);
    first.setLang('en');
    TestBed.resetTestingModule();

    window.history.replaceState(null, '', '/?lang=pt-BR');
    const second = TestBed.inject(I18nService);
    expect(second.lang()).toBe('pt');

    TestBed.resetTestingModule();
    window.history.replaceState(null, '', '/?lang=es');
    const third = TestBed.inject(I18nService);
    expect(third.lang()).toBe('pt');
  });
});
