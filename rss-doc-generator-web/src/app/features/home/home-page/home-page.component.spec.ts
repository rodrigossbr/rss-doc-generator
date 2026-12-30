import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter, Router } from '@angular/router';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { ActionButtonComponent } from '@shared';
import { vi } from 'vitest';
import { HomePageComponent } from './home-page.component';

describe('HomePageComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HomePageComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        provideRouter([{ path: '**', children: [] }]),
      ],
    }).compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');
  });

  it('should render overview, workflow steps, all 8 formats, and navigate via CTA buttons', () => {
    const fixture = TestBed.createComponent(HomePageComponent);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Centralize templates e gere documentos dinâmicos em segundos');
    expect(text).toContain('Como funciona');
    expect(text).toContain('Formatos suportados');
    expect(text).toContain('Explore os módulos');
    for (const fmt of ['DOCX', 'ODT', 'XLSX', 'ODS', 'HTML', 'XML', 'CSV', 'TXT']) {
      expect(text).toContain(fmt);
    }

    const buttons = fixture.debugElement.queryAll(By.directive(ActionButtonComponent));
    expect(buttons).toHaveLength(4);

    buttons[0].triggerEventHandler('clicked', undefined);
    expect(navigateSpy).toHaveBeenCalledWith(['/templates']);

    buttons[1].triggerEventHandler('clicked', undefined);
    expect(navigateSpy).toHaveBeenCalledWith(['/generate']);

    buttons[2].triggerEventHandler('clicked', undefined);
    expect(navigateSpy).toHaveBeenCalledWith(['/examples']);

    buttons[3].triggerEventHandler('clicked', undefined);
    expect(navigateSpy).toHaveBeenCalledWith(['/examples']);
  });
});
