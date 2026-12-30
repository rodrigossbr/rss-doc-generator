import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import {
  DownloadedFileResult,
  PagedModel,
  RetentionPolicyResponse,
  SupportedDocumentType,
  TemplateExamplePayload,
  TemplateResponse,
} from '@core/models';
import { DocumentApiService, TemplateApiService } from '@core/services';
import { FileDownloadUtil } from '@core/utils';
import { ActionButtonComponent } from '@shared';
import { Subject, of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { GeneratorPageComponent } from './generator-page.component';

describe('GeneratorPageComponent', () => {
  const docxTemplate: TemplateResponse = {
    id: 'tpl-1',
    code: 'contrato-padrao',
    name: 'Contrato Padrão',
    description: 'Contrato',
    type: 'DOCX',
    originalFileName: 'contrato.docx',
    contentType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    size: 1024,
    variables: [
      { name: 'cliente', kind: 'TEXT', repeatable: false, fields: [] },
      { name: 'logo', kind: 'IMAGE', repeatable: false, fields: [] },
      { name: 'clausulas', kind: 'LIST', repeatable: true, fields: [] },
      {
        name: 'itens',
        kind: 'TABLE',
        repeatable: true,
        fields: [{ name: 'descricao', kind: 'TEXT', repeatable: false, fields: [] }],
      },
      { name: 'bloco', kind: 'SECTION', repeatable: false, fields: [] },
    ],
    createdAt: '2026-12-15T10:00:00Z',
    updatedAt: '2026-12-15T10:00:00Z',
  };

  const csvTemplate: TemplateResponse = {
    id: 'tpl-2',
    code: 'relatorio-csv',
    name: 'Relatório CSV',
    description: 'Exportação CSV',
    type: 'CSV',
    originalFileName: 'relatorio.csv',
    contentType: 'text/csv',
    size: 512,
    variables: [],
    createdAt: '2026-12-15T10:00:00Z',
    updatedAt: '2026-12-15T10:00:00Z',
  };

  const mockTypes: SupportedDocumentType[] = [
    {
      type: 'DOCX',
      extension: 'docx',
      mediaType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      defaultOutputFormat: 'DOCX',
      supportedOutputFormats: ['DOCX', 'PDF', 'PDFA'],
    },
    {
      type: 'CSV',
      extension: 'csv',
      mediaType: 'text/csv',
      defaultOutputFormat: 'CSV',
      supportedOutputFormats: ['CSV'],
    },
  ];

  const mockExample: TemplateExamplePayload = {
    templateId: 'tpl-1',
    code: 'contrato-padrao',
    outputFormat: 'DOCX',
    fileName: 'contrato-padrao',
    storeCopy: false,
    data: { cliente: 'João' },
  };

  const mockRetentionPolicy: RetentionPolicyResponse = {
    generatedDocumentsDays: 30,
    generatedDocumentsAutoCleanupEnabled: true,
    auditLogsDays: 90,
    auditLogsAutoCleanupEnabled: true,
    cleanupCron: '0 0 3 * * *',
    batchSize: 500,
  };

  interface SetupOptions {
    templates?: TemplateResponse[];
    supportedTypes?: SupportedDocumentType[];
    queryCode?: string | null;
    templatesError?: Error;
    exampleError?: Error;
    exampleResponse?: Subject<TemplateExamplePayload>;
    supportedTypesError?: Error;
    retentionPolicyError?: Error;
  }

  const flushMicrotasks = async (): Promise<void> => {
    await new Promise<void>((resolve) => {
      setTimeout(resolve, 0);
    });
  };

  const setup = async (options: SetupOptions = {}) => {
    const templates = options.templates ?? [docxTemplate, csvTemplate];
    const supportedTypes = options.supportedTypes ?? mockTypes;
    const listSpy = options.templatesError
      ? vi.fn().mockReturnValue(throwError(() => options.templatesError))
      : vi.fn().mockReturnValue(
          of<PagedModel<TemplateResponse>>({
            content: templates,
            page: { size: 100, number: 0, totalElements: templates.length, totalPages: 1 },
          }),
        );
    const exampleSpy = options.exampleError
      ? vi.fn().mockReturnValue(throwError(() => options.exampleError))
      : vi.fn().mockReturnValue(options.exampleResponse?.asObservable() ?? of(mockExample));
    const generateSpy = vi.fn().mockReturnValue(
      of({
        blob: new Blob(['doc']),
        fileName: 'contrato-padrao.pdf',
        storedDocumentId: 'doc-99',
      }),
    );
    const snackOpenSpy = vi.fn();

    await TestBed.configureTestingModule({
      imports: [GeneratorPageComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              queryParamMap: convertToParamMap(
                options.queryCode ? { code: options.queryCode } : {},
              ),
            },
          },
        },
        {
          provide: DocumentApiService,
          useValue: {
            getSupportedTypes: options.supportedTypesError
              ? vi.fn().mockReturnValue(throwError(() => options.supportedTypesError))
              : vi.fn().mockReturnValue(of(supportedTypes)),
            getRetentionPolicy: options.retentionPolicyError
              ? vi.fn().mockReturnValue(throwError(() => options.retentionPolicyError))
              : vi.fn().mockReturnValue(of(mockRetentionPolicy)),
            generate: generateSpy,
          },
        },
        {
          provide: TemplateApiService,
          useValue: {
            list: listSpy,
            getExamplePayloadById: exampleSpy,
          },
        },
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: { open: snackOpenSpy } })
      .compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');

    const fixture = TestBed.createComponent(GeneratorPageComponent);
    fixture.detectChanges();
    await flushMicrotasks();
    if (!options.exampleResponse) {
      await fixture.whenStable();
    }
    fixture.detectChanges();

    return { fixture, listSpy, exampleSpy, generateSpy, snackOpenSpy };
  };

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should load initial template with all variable kinds, repeatable tag, fields, and example JSON', async () => {
    const { fixture, exampleSpy } = await setup();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Gerar Documento');
    expect(text).toContain('contrato-padrao');
    expect(text).toContain('cliente');
    expect(text).toContain('logo');
    expect(text).toContain('clausulas');
    expect(text).toContain('itens');
    expect(text).toContain('bloco');
    expect(text).toContain('Lista / Repetível');
    expect(text).toContain('descricao');
    expect(text).toContain('Sem gravação de cópia (modo leve)');

    // Click reload example button
    const buttons = fixture.debugElement.queryAll(By.directive(ActionButtonComponent));
    buttons[1].triggerEventHandler('clicked', undefined);
    await flushMicrotasks();
    expect(exampleSpy.mock.calls.length).toBeGreaterThanOrEqual(2);
  });

  it('should keep example loading stable until the request completes', async () => {
    const exampleResponse = new Subject<TemplateExamplePayload>();
    const { fixture, exampleSpy } = await setup({ exampleResponse });
    const instance = fixture.componentInstance as unknown as {
      generatorModel: {
        update: (fn: (prev: Record<string, unknown>) => Record<string, unknown>) => void;
      };
    };
    const exampleButton = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[1]
      .componentInstance as ActionButtonComponent;

    expect(exampleButton.loading()).toBe(true);

    const initialRequestCount = exampleSpy.mock.calls.length;
    instance.generatorModel.update((prev) => ({ ...prev, fileName: 'alterado' }));
    fixture.detectChanges();
    await flushMicrotasks();

    expect(exampleSpy).toHaveBeenCalledTimes(initialRequestCount);
    expect(exampleButton.loading()).toBe(true);

    exampleResponse.next(mockExample);
    exampleResponse.complete();
    await flushMicrotasks();
    fixture.detectChanges();

    expect(exampleButton.loading()).toBe(false);
  });

  it('should select template matching route query param code and show empty variables message', async () => {
    const { fixture } = await setup({ queryCode: 'relatorio-csv' });

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('relatorio-csv');
    expect(text).toContain('Nenhuma variável detectada neste template.');
    expect(text).toContain('Codificação (charset)');
    expect(text).toContain('Quebra de linha');
    expect(text).not.toContain('Imagem → Base64');
  });

  it('should compute fallback formats when supportedTypes is empty for PDF-capable and text-only templates', async () => {
    const { fixture } = await setup({ supportedTypes: [] });

    const instance = fixture.componentInstance as unknown as {
      availableFormats: () => string[];
      generatorModel: {
        update: (fn: (prev: Record<string, unknown>) => Record<string, unknown>) => void;
      };
    };

    expect(instance.availableFormats()).toEqual(['DOCX', 'PDF', 'PDFA']);

    instance.generatorModel.update((prev) => ({ ...prev, templateId: 'tpl-2' }));
    fixture.detectChanges();
    await flushMicrotasks();
    fixture.detectChanges();

    expect(instance.availableFormats()).toEqual(['CSV']);
  });

  it('should validate JSON syntax and non-object JSON and format valid/invalid JSON', async () => {
    const { fixture, snackOpenSpy } = await setup();
    const textarea = fixture.debugElement.query(By.css('textarea.json-editor'))
      .nativeElement as HTMLTextAreaElement;

    // Non-object JSON (array)
    textarea.value = '[1, 2, 3]';
    textarea.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'O campo de dados deve ser um objeto JSON',
    );

    // Invalid JSON syntax
    textarea.value = '{ invalido }';
    textarea.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Sintaxe JSON inválida.');

    // Click Formatar with invalid JSON -> snackbar
    const buttons = fixture.debugElement.queryAll(By.directive(ActionButtonComponent));
    buttons[2].triggerEventHandler('clicked', undefined);
    expect(snackOpenSpy).toHaveBeenCalledWith(
      'JSON inválido. Verifique aspas e vírgulas.',
      'Fechar',
      { duration: 3500 },
    );

    // Click Formatar with compact valid JSON -> pretty formatted
    textarea.value = '{"cliente":"Maria"}';
    textarea.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    buttons[2].triggerEventHandler('clicked', undefined);
    fixture.detectChanges();
    expect(textarea.value).toBe('{\n  "cliente": "Maria"\n}');
  });

  it('should convert picked image to Base64 and copy to clipboard, and handle empty or error cases', async () => {
    const { fixture, snackOpenSpy } = await setup();
    const imgInputEl = fixture.debugElement.query(By.css('input[type="file"]'))
      .nativeElement as HTMLInputElement;
    const clickSpy = vi.spyOn(imgInputEl, 'click').mockImplementation(() => undefined);

    const imgBtn = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[0];
    imgBtn.triggerEventHandler('clicked', undefined);
    expect(clickSpy).toHaveBeenCalled();

    // Empty files -> no-op
    fixture.debugElement
      .query(By.css('input[type="file"]'))
      .triggerEventHandler('change', { target: { files: [], value: 'x' } });
    await flushMicrotasks();
    expect(snackOpenSpy).not.toHaveBeenCalled();

    // Success conversion + clipboard write
    const writeTextSpy = vi.fn().mockResolvedValue(undefined);
    Object.defineProperty(navigator, 'clipboard', {
      value: { writeText: writeTextSpy },
      configurable: true,
    });
    vi.spyOn(FileDownloadUtil, 'fileToDataUri').mockResolvedValueOnce('data:image/png;base64,AAA');

    const imgFile = new File(['img'], 'logo.png', { type: 'image/png' });
    fixture.debugElement
      .query(By.css('input[type="file"]'))
      .triggerEventHandler('change', { target: { files: [imgFile], value: 'logo.png' } });
    await flushMicrotasks();

    expect(writeTextSpy).toHaveBeenCalledWith('data:image/png;base64,AAA');
    expect(snackOpenSpy).toHaveBeenCalledWith(
      'Imagem "logo.png" convertida para Base64 e copiada para a área de transferência!',
      'OK',
      { duration: 4500 },
    );

    // Conversion error -> snackbar
    vi.spyOn(FileDownloadUtil, 'fileToDataUri').mockRejectedValueOnce(new Error('Falha leitura'));
    fixture.debugElement
      .query(By.css('input[type="file"]'))
      .triggerEventHandler('change', { target: { files: [imgFile], value: 'logo.png' } });
    await flushMicrotasks();

    expect(snackOpenSpy).toHaveBeenCalledWith(
      'Não foi possível converter/copiar a imagem.',
      'Fechar',
      { duration: 4000 },
    );
  });

  it('should generate PDF/A with pdfUa and stored copy, CSV with encoding options, and handle generation error', async () => {
    const triggerSpy = vi
      .spyOn(FileDownloadUtil, 'triggerBrowserDownload')
      .mockImplementation(() => undefined);
    const { fixture, generateSpy, snackOpenSpy } = await setup();

    const instance = fixture.componentInstance as unknown as {
      generatorModel: {
        update: (fn: (prev: Record<string, unknown>) => Record<string, unknown>) => void;
      };
    };

    // PDF/A with pdfUa=true, empty fileName fallback, storedDocumentId returned
    instance.generatorModel.update((prev) => ({
      ...prev,
      outputFormat: 'PDFA',
      pdfUa: true,
      storeCopy: true,
      fileName: '',
    }));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Acessibilidade PDF/UA');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'remoção automática após 30 dias',
    );

    const formEl = fixture.debugElement.query(By.css('form'));
    formEl.triggerEventHandler('submit', new Event('submit'));
    await flushMicrotasks();
    await fixture.whenStable();

    expect(generateSpy).toHaveBeenCalledWith({
      code: 'contrato-padrao',
      outputFormat: 'PDFA',
      fileName: 'contrato-padrao',
      storeCopy: true,
      pdfUa: true,
      charset: undefined,
      lineEnding: undefined,
      data: { cliente: 'João' },
    });
    expect(triggerSpy).toHaveBeenCalledWith(expect.any(Blob), 'contrato-padrao.pdf');
    expect(snackOpenSpy).toHaveBeenCalledWith(
      'Documento "contrato-padrao.pdf" gerado! • Cópia salva (ID: doc-99)',
      'OK',
      { duration: 5000 },
    );

    // CSV with charset, lineEnding, explicit fileName, storedDocumentId: null
    generateSpy.mockReturnValueOnce(
      of({
        blob: new Blob(['a;b']),
        fileName: 'export.csv',
        storedDocumentId: null,
      }),
    );
    instance.generatorModel.update((prev) => ({
      ...prev,
      templateId: 'tpl-2',
      outputFormat: 'CSV',
      fileName: 'export',
      storeCopy: false,
      charset: 'ISO_8859_1',
      lineEnding: 'CRLF',
    }));
    fixture.detectChanges();
    await flushMicrotasks();
    fixture.detectChanges();

    // Update fileName explicitly after template-sync effect
    instance.generatorModel.update((prev) => ({
      ...prev,
      fileName: 'export',
    }));
    fixture.detectChanges();

    const buttonsForCsv = fixture.debugElement.queryAll(By.directive(ActionButtonComponent));
    const generateBtn = buttonsForCsv[buttonsForCsv.length - 1];
    generateBtn.triggerEventHandler('clicked', undefined);
    await flushMicrotasks();
    await fixture.whenStable();

    expect(generateSpy).toHaveBeenLastCalledWith({
      code: 'relatorio-csv',
      outputFormat: 'CSV',
      fileName: 'export',
      storeCopy: false,
      pdfUa: undefined,
      charset: 'ISO_8859_1',
      lineEnding: 'CRLF',
      data: { cliente: 'João' },
    });
    expect(snackOpenSpy).toHaveBeenCalledWith('Documento "export.csv" gerado!', 'OK', {
      duration: 5000,
    });

    // Generation error -> snackbar
    generateSpy.mockReturnValueOnce(throwError(() => new Error('Erro geração')));
    generateBtn.triggerEventHandler('clicked', undefined);
    await flushMicrotasks();
    await fixture.whenStable();

    expect(snackOpenSpy).toHaveBeenCalledWith('Erro geração', 'Fechar', { duration: 6000 });
  });

  it('should render placeholder sidebar when no templates exist and guard generate without selection', async () => {
    const { fixture, generateSpy } = await setup({ templates: [] });

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Selecione um template para ver as variáveis esperadas',
    );

    const formEl = fixture.debugElement.query(By.css('form'));
    formEl.triggerEventHandler('submit', new Event('submit'));
    await flushMicrotasks();

    expect(generateSpy).not.toHaveBeenCalled();
  });

  it('should show snackbar errors when templates or example payload fail to load', async () => {
    const { snackOpenSpy: templatesSnack } = await setup({
      templatesError: new Error('Erro templates'),
    });
    expect(templatesSnack).toHaveBeenCalledWith('Erro templates', 'Fechar', { duration: 5000 });

    TestBed.resetTestingModule();

    const { fixture: exampleFixture, snackOpenSpy: exampleSnack } = await setup({
      exampleError: new Error('Erro exemplo'),
    });
    expect(exampleSnack).toHaveBeenCalledWith('Erro exemplo', 'Fechar', { duration: 4000 });
    const exampleButton = exampleFixture.debugElement.queryAll(
      By.directive(ActionButtonComponent),
    )[1].componentInstance as ActionButtonComponent;
    expect(exampleButton.loading()).toBe(false);
  });

  it('should show submitting text while generating and handle empty supportedOutputFormats and supportedTypes errors', async () => {
    vi.spyOn(FileDownloadUtil, 'triggerBrowserDownload').mockImplementation(() => undefined);

    // 1) supportedTypes error fallback + pending generate Subject
    const { fixture, generateSpy } = await setup({
      supportedTypesError: new Error('Falha tipos'),
      retentionPolicyError: new Error('Falha retenção'),
    });

    const pending$ = new Subject<DownloadedFileResult>();
    generateSpy.mockReturnValueOnce(pending$.asObservable());

    const buttonsForCsv = fixture.debugElement.queryAll(By.directive(ActionButtonComponent));
    const generateBtn = buttonsForCsv[buttonsForCsv.length - 1];
    generateBtn.triggerEventHandler('clicked', undefined);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Gerando documento...');

    pending$.next({
      blob: new Blob(['ok']),
      fileName: 'contrato-padrao.docx',
      storedDocumentId: null,
    });
    pending$.complete();
    await flushMicrotasks();
    await fixture.whenStable();

    // 2) Template with empty supportedOutputFormats -> outputFormat remains '' -> undefined on API calls
    TestBed.resetTestingModule();
    const { fixture: emptyFmtFixture, generateSpy: emptyFmtGen } = await setup({
      templates: [csvTemplate],
      supportedTypes: [
        {
          type: 'CSV',
          extension: 'csv',
          mediaType: 'text/csv',
          defaultOutputFormat: 'CSV',
          supportedOutputFormats: [],
        },
      ],
    });

    const emptyFmtButtons = emptyFmtFixture.debugElement.queryAll(
      By.directive(ActionButtonComponent),
    );
    const genBtn2 = emptyFmtButtons[emptyFmtButtons.length - 1];
    genBtn2.triggerEventHandler('clicked', undefined);
    await flushMicrotasks();
    await emptyFmtFixture.whenStable();

    expect(emptyFmtGen).toHaveBeenCalledWith(
      expect.objectContaining({
        code: 'relatorio-csv',
        outputFormat: undefined,
      }),
    );
  });
});
