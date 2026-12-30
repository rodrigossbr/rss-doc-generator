import { BreakpointObserver, BreakpointState } from '@angular/cdk/layout';
import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { IconButtonComponent } from '@shared';
import { BehaviorSubject } from 'rxjs';
import { version as appVersion } from '../../package.json';
import { App } from './app';

describe('App', () => {
  let breakpoint$: BehaviorSubject<BreakpointState>;

  beforeEach(async () => {
    localStorage.removeItem('rss-doc-generator:theme');
    localStorage.removeItem('rss-doc-generator:lang');
    document.documentElement.classList.remove('dark-theme', 'light-theme');
    document.documentElement.style.colorScheme = '';
    breakpoint$ = new BehaviorSubject<BreakpointState>({ matches: false, breakpoints: {} });

    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        provideRouter([{ path: '**', children: [] }]),
        {
          provide: BreakpointObserver,
          useValue: {
            observe: () => breakpoint$.asObservable(),
          },
        },
      ],
    }).compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');
  });

  it('should create the app shell', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render navigation menu and toggle drawer on handset mode', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('RSS Doc Generator');
    expect(compiled.textContent).toContain('Início');
    expect(compiled.textContent).toContain('Templates');
    expect(compiled.textContent).toContain('Gerar Documento');
    expect(compiled.textContent).toContain('Histórico');
    expect(compiled.textContent).toContain('Exemplos & Sintaxe');
    expect(compiled.textContent).toContain('Todos os direitos reservados.');
    expect(compiled.textContent).toContain(`v${appVersion}`);
    expect(compiled.textContent).toContain('Rodrigo S. Santos');
    expect(compiled.textContent).toContain('Licença MIT');

    breakpoint$.next({ matches: true, breakpoints: {} });
    fixture.detectChanges();
    await fixture.whenStable();

    const menuBtn = compiled.querySelector<HTMLButtonElement>('button[aria-label="Abrir menu"]');
    expect(menuBtn).toBeTruthy();
    menuBtn?.click();
    fixture.detectChanges();

    const navLink = compiled.querySelector<HTMLAnchorElement>('mat-nav-list a');
    navLink?.click();
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should default to dark theme and toggle between dark and light via toolbar button', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    const themeBtn = fixture.debugElement.query(By.directive(IconButtonComponent));
    expect(themeBtn).toBeTruthy();
    expect(document.documentElement.classList.contains('dark-theme')).toBe(true);
    expect(document.documentElement.classList.contains('light-theme')).toBe(false);

    themeBtn.triggerEventHandler('clicked', new MouseEvent('click'));
    fixture.detectChanges();
    await fixture.whenStable();

    expect(document.documentElement.classList.contains('dark-theme')).toBe(false);
    expect(document.documentElement.classList.contains('light-theme')).toBe(true);

    themeBtn.triggerEventHandler('clicked', new MouseEvent('click'));
    fixture.detectChanges();
    await fixture.whenStable();

    expect(document.documentElement.classList.contains('dark-theme')).toBe(true);
    expect(document.documentElement.classList.contains('light-theme')).toBe(false);
  });

  it('should toggle language between PT and EN via toolbar pill', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;
    const langBtn = compiled.querySelector<HTMLButtonElement>('.lang-btn');
    expect(langBtn).toBeTruthy();
    expect(compiled.textContent).toContain('Início');

    langBtn?.click();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(compiled.textContent).toContain('Home');
    expect(compiled.textContent).toContain('Generate Document');

    langBtn?.click();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(compiled.textContent).toContain('Início');
  });
});
