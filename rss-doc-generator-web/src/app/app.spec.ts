import { BreakpointObserver, BreakpointState } from '@angular/cdk/layout';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { BehaviorSubject } from 'rxjs';
import { App } from './app';

describe('App', () => {
  let breakpoint$: BehaviorSubject<BreakpointState>;

  beforeEach(async () => {
    breakpoint$ = new BehaviorSubject<BreakpointState>({ matches: false, breakpoints: {} });

    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRouter([{ path: '**', children: [] }]),
        {
          provide: BreakpointObserver,
          useValue: {
            observe: () => breakpoint$.asObservable(),
          },
        },
      ],
    }).compileComponents();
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
    expect(compiled.textContent).toContain('Templates');
    expect(compiled.textContent).toContain('Gerar Documento');
    expect(compiled.textContent).toContain('Histórico');
    expect(compiled.textContent).toContain('Exemplos & Sintaxe');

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
});
