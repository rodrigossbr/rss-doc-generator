import { TestBed } from '@angular/core/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { By } from '@angular/platform-browser';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { TemplateExampleGuide } from '@core/models';
import { TemplateExampleApiService } from '@core/services';
import { FileDownloadUtil } from '@core/utils';
import { ActionButtonComponent } from '@shared';
import { Subject, of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { ExamplesPageComponent } from './examples-page.component';

describe('ExamplesPageComponent', () => {
  const mockGuides: TemplateExampleGuide[] = [
    {
      type: 'HTML',
      engine: 'FreeMarker',
      fileName: 'exemplo.html',
      mediaType: 'text/html',
      downloadUrl: '/api/v1/template-examples/HTML/download',
      summary: 'Template HTML para e-mails.',
      syntaxRules: [{ syntax: '${cliente}', description: 'Nome do cliente' }],
      sampleContent: '<h1>Olá ${cliente}</h1>',
      sampleData: { cliente: 'Maria' },
    },
    {
      type: 'DOCX',
      engine: 'Poi-tl',
      fileName: 'exemplo.docx',
      mediaType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      downloadUrl: '/api/v1/template-examples/DOCX/download',
      summary: 'Template binário Word.',
      syntaxRules: [{ syntax: '{{cliente}}', description: 'Nome do cliente' }],
      sampleContent: null,
      sampleData: { cliente: 'Maria' },
    },
  ];

  const getExamplesSpy = vi.fn();
  const downloadExampleSpy = vi.fn();
  const snackBarOpenSpy = vi.fn();

  beforeEach(async () => {
    getExamplesSpy.mockReset().mockReturnValue(of(mockGuides));
    downloadExampleSpy.mockReset();
    snackBarOpenSpy.mockReset();

    await TestBed.configureTestingModule({
      imports: [ExamplesPageComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        {
          provide: TemplateExampleApiService,
          useValue: {
            list: getExamplesSpy,
            download: downloadExampleSpy,
          },
        },
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: { open: snackBarOpenSpy } })
      .compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should load guides, download sample, copy template/json, and handle errors', async () => {
    const downloadBrowserSpy = vi
      .spyOn(FileDownloadUtil, 'triggerBrowserDownload')
      .mockImplementation(() => undefined);
    const writeTextSpy = vi.fn().mockResolvedValue(undefined);
    Object.defineProperty(navigator, 'clipboard', {
      value: { writeText: writeTextSpy },
      configurable: true,
    });

    downloadExampleSpy.mockReturnValueOnce(
      of({ blob: new Blob(['<h1>Hi</h1>']), fileName: 'exemplo.html', storedDocumentId: null }),
    );

    const fixture = TestBed.createComponent(ExamplesPageComponent);
    fixture.detectChanges();
    await new Promise<void>((resolve) => {
      setTimeout(resolve, 0);
    });
    await fixture.whenStable();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Exemplos & Sintaxe de Templates');
    expect(text).toContain('FreeMarker');
    expect(text).toContain('${cliente}');

    const actionButtons = fixture.debugElement.queryAll(By.directive(ActionButtonComponent));
    // 0: Baixar exemplo.html, 1: Copiar conteúdo, 2: Copiar JSON
    actionButtons[0].triggerEventHandler('clicked', new MouseEvent('click'));
    await fixture.whenStable();
    expect(downloadBrowserSpy).toHaveBeenCalledTimes(1);

    // Erro ao baixar exemplo
    downloadExampleSpy.mockReturnValueOnce(throwError(() => new Error('Falha download')));
    actionButtons[0].triggerEventHandler('clicked', new MouseEvent('click'));
    await fixture.whenStable();
    expect(snackBarOpenSpy).toHaveBeenCalledWith('Falha download', 'Fechar', { duration: 5000 });

    // Copiar conteúdo e copiar JSON com sucesso
    actionButtons[1].triggerEventHandler('clicked', new MouseEvent('click'));
    actionButtons[2].triggerEventHandler('clicked', new MouseEvent('click'));
    await fixture.whenStable();
    expect(writeTextSpy).toHaveBeenCalledTimes(2);

    // Erro ao copiar para clipboard
    writeTextSpy.mockRejectedValueOnce(new Error('denied'));
    actionButtons[1].triggerEventHandler('clicked', new MouseEvent('click'));
    await fixture.whenStable();
    expect(snackBarOpenSpy).toHaveBeenCalledWith(
      'Não foi possível copiar para a área de transferência.',
      'Fechar',
      { duration: 3000 },
    );
  });

  it('should render empty state, notify on load error, and allow reload', async () => {
    getExamplesSpy.mockReturnValueOnce(throwError(() => new Error('API indisponível')));

    const fixture = TestBed.createComponent(ExamplesPageComponent);
    fixture.detectChanges();
    await new Promise<void>((resolve) => {
      setTimeout(resolve, 0);
    });
    await fixture.whenStable();
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Não foi possível carregar os exemplos',
    );
    expect(snackBarOpenSpy).toHaveBeenCalledWith('API indisponível', 'Fechar', { duration: 5000 });

    getExamplesSpy.mockReturnValueOnce(of(mockGuides));
    const retryBtn = fixture.debugElement.query(By.directive(ActionButtonComponent));
    retryBtn.triggerEventHandler('clicked', new MouseEvent('click'));
    await new Promise<void>((resolve) => {
      setTimeout(resolve, 0);
    });
    await fixture.whenStable();
    fixture.detectChanges();
    expect(getExamplesSpy).toHaveBeenCalledTimes(2);
  });

  it('should render loading progress bar while examples are pending', () => {
    const pending$ = new Subject<TemplateExampleGuide[]>();
    getExamplesSpy.mockReturnValueOnce(pending$.asObservable());

    const fixture = TestBed.createComponent(ExamplesPageComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).querySelector('mat-progress-bar')).toBeTruthy();
    pending$.complete();
  });
});
