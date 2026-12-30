import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { MatDialog } from '@angular/material/dialog';
import { MatPaginator } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { provideRouter, Router } from '@angular/router';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { PagedModel, SupportedDocumentType, TemplateResponse } from '@core/models';
import { DocumentApiService, TemplateApiService } from '@core/services';
import { FileDownloadUtil } from '@core/utils';
import { ActionButtonComponent, IconButtonComponent, SearchInputComponent } from '@shared';
import { Subject, of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { TemplatesPageComponent } from './templates-page.component';

describe('TemplatesPageComponent', () => {
  const fullTemplate: TemplateResponse = {
    id: 'tpl-1',
    code: 'proposta-comercial',
    name: 'Proposta Comercial',
    description: 'Modelo comercial',
    type: 'DOCX',
    originalFileName: 'proposta.docx',
    contentType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    size: 3072,
    variables: [
      {
        name: 'itens',
        kind: 'TABLE',
        repeatable: true,
        fields: [{ name: 'descricao', kind: 'TEXT', repeatable: false, fields: [] }],
      },
      { name: 'empresa', kind: 'TEXT', repeatable: false, fields: [] },
      { name: 'logo', kind: 'IMAGE', repeatable: false, fields: [] },
      { name: 'total', kind: 'TEXT', repeatable: false, fields: [] },
      { name: 'observacao', kind: 'TEXT', repeatable: false, fields: [] },
    ],
    createdAt: '2026-12-15T10:00:00Z',
    updatedAt: '2026-12-15T11:00:00Z',
  };

  const minimalTemplate: TemplateResponse = {
    id: 'tpl-2',
    code: 'recibo-simples',
    name: 'Recibo Simples',
    description: '',
    type: 'TXT',
    originalFileName: 'recibo.txt',
    contentType: 'text/plain',
    size: 128,
    variables: [],
    createdAt: '2026-12-14T09:00:00Z',
    updatedAt: '',
  };

  const mockTemplates: PagedModel<TemplateResponse> = {
    content: [fullTemplate, minimalTemplate],
    page: { size: 20, number: 0, totalElements: 2, totalPages: 1 },
  };

  const mockTypes: SupportedDocumentType[] = [
    {
      type: 'DOCX',
      extension: 'docx',
      mediaType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      defaultOutputFormat: 'DOCX',
      supportedOutputFormats: ['DOCX', 'PDF', 'PDFA'],
    },
  ];

  let listSpy: ReturnType<typeof vi.fn>;
  let supportedTypesSpy: ReturnType<typeof vi.fn>;
  let downloadOriginalSpy: ReturnType<typeof vi.fn>;
  let deleteSpy: ReturnType<typeof vi.fn>;
  let dialogOpenSpy: ReturnType<typeof vi.fn>;
  let snackOpenSpy: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    listSpy = vi.fn().mockReturnValue(of(mockTemplates));
    supportedTypesSpy = vi.fn().mockReturnValue(of(mockTypes));
    downloadOriginalSpy = vi.fn().mockReturnValue(
      of({
        blob: new Blob(['docx']),
        fileName: 'proposta.docx',
        storedDocumentId: null,
      }),
    );
    deleteSpy = vi.fn().mockReturnValue(of(undefined));
    dialogOpenSpy = vi.fn().mockReturnValue({
      afterClosed: () => of(undefined),
    });
    snackOpenSpy = vi.fn();

    await TestBed.configureTestingModule({
      imports: [TemplatesPageComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        provideRouter([]),
        {
          provide: DocumentApiService,
          useValue: {
            getSupportedTypes: supportedTypesSpy,
          },
        },
        {
          provide: TemplateApiService,
          useValue: {
            list: listSpy,
            downloadOriginal: downloadOriginalSpy,
            delete: deleteSpy,
          },
        },
      ],
    })
      .overrideProvider(MatDialog, { useValue: { open: dialogOpenSpy } })
      .overrideProvider(MatSnackBar, { useValue: { open: snackOpenSpy } })
      .compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should load and display templates table with variables, overflow pill, and empty variables state', async () => {
    const fixture = TestBed.createComponent(TemplatesPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Templates');
    expect(text).toContain('Proposta Comercial');
    expect(text).toContain('proposta-comercial');
    expect(text).toContain('Modelo comercial');
    expect(text).toContain('empresa');
    expect(text).toContain('+1');
    expect(text).toContain('Recibo Simples');
    expect(text).toContain('Sem variáveis');
  });

  it('should apply search filters via search submit and filter button and handle pagination', async () => {
    const fixture = TestBed.createComponent(TemplatesPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const searchInput = fixture.debugElement.query(By.directive(SearchInputComponent));
    const nativeInput = searchInput.query(By.css('input')).nativeElement as HTMLInputElement;
    nativeInput.value = 'proposta';
    nativeInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    searchInput.triggerEventHandler('submitted', undefined);
    fixture.detectChanges();
    await fixture.whenStable();

    expect(listSpy).toHaveBeenLastCalledWith({
      type: null,
      search: 'proposta',
      page: 0,
      size: 20,
    });

    const filterBtn = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[1];
    filterBtn.triggerEventHandler('clicked', undefined);
    fixture.detectChanges();
    await fixture.whenStable();

    const paginator = fixture.debugElement.query(By.directive(MatPaginator));
    paginator.triggerEventHandler('page', { pageIndex: 1, pageSize: 50, length: 60 });
    fixture.detectChanges();
    await fixture.whenStable();

    expect(listSpy).toHaveBeenLastCalledWith({
      type: null,
      search: 'proposta',
      page: 1,
      size: 50,
    });
  });

  it('should open create and edit dialogs and reload on save', async () => {
    const fixture = TestBed.createComponent(TemplatesPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    // Create canceled
    const newButton = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[0];
    newButton.triggerEventHandler('clicked', undefined);
    expect(dialogOpenSpy).toHaveBeenCalledTimes(1);
    expect(snackOpenSpy).not.toHaveBeenCalled();

    // Create saved
    dialogOpenSpy.mockReturnValueOnce({
      afterClosed: () => of(fullTemplate),
    });
    newButton.triggerEventHandler('clicked', undefined);
    await fixture.whenStable();

    expect(snackOpenSpy).toHaveBeenCalledWith('Template "Proposta Comercial" carregado!', 'OK', {
      duration: 3500,
    });

    // Edit saved
    dialogOpenSpy.mockReturnValueOnce({
      afterClosed: () => of(fullTemplate),
    });
    const rowIconButtons = fixture.debugElement.queryAll(By.directive(IconButtonComponent));
    rowIconButtons[2].triggerEventHandler('clicked', undefined);
    await fixture.whenStable();

    expect(snackOpenSpy).toHaveBeenCalledWith('Template "Proposta Comercial" atualizado!', 'OK', {
      duration: 3500,
    });
  });

  it('should navigate to generator, download original template, and handle download errors', async () => {
    const router = TestBed.inject(Router);
    const navSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const triggerSpy = vi
      .spyOn(FileDownloadUtil, 'triggerBrowserDownload')
      .mockImplementation(() => undefined);

    const fixture = TestBed.createComponent(TemplatesPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const rowIconButtons = fixture.debugElement.queryAll(By.directive(IconButtonComponent));

    // Generate button
    rowIconButtons[0].triggerEventHandler('clicked', undefined);
    expect(navSpy).toHaveBeenCalledWith(['/generate'], {
      queryParams: { code: 'proposta-comercial' },
    });

    // Download success
    rowIconButtons[1].triggerEventHandler('clicked', undefined);
    await fixture.whenStable();
    expect(downloadOriginalSpy).toHaveBeenCalledWith('tpl-1', 'proposta.docx');
    expect(triggerSpy).toHaveBeenCalledWith(expect.any(Blob), 'proposta.docx');

    // Download error
    downloadOriginalSpy.mockReturnValueOnce(throwError(() => new Error('Falha download')));
    rowIconButtons[1].triggerEventHandler('clicked', undefined);
    await fixture.whenStable();
    expect(snackOpenSpy).toHaveBeenCalledWith('Falha download', 'Fechar', { duration: 5000 });
  });

  it('should handle template deletion cancel, success, and error flows', async () => {
    const fixture = TestBed.createComponent(TemplatesPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const deleteButton = fixture.debugElement.queryAll(By.directive(IconButtonComponent))[3];

    // Canceled
    dialogOpenSpy.mockReturnValueOnce({
      afterClosed: () => of(false),
    });
    deleteButton.triggerEventHandler('clicked', undefined);
    await fixture.whenStable();
    expect(deleteSpy).not.toHaveBeenCalled();

    // Confirmed success
    dialogOpenSpy.mockReturnValueOnce({
      afterClosed: () => of(true),
    });
    deleteButton.triggerEventHandler('clicked', undefined);
    await fixture.whenStable();
    expect(deleteSpy).toHaveBeenCalledWith('tpl-1');
    expect(snackOpenSpy).toHaveBeenCalledWith('Template removido com sucesso.', 'OK', {
      duration: 3000,
    });

    // Confirmed error
    dialogOpenSpy.mockReturnValueOnce({
      afterClosed: () => of(true),
    });
    deleteSpy.mockReturnValueOnce(throwError(() => new Error('Erro remover')));
    deleteButton.triggerEventHandler('clicked', undefined);
    await fixture.whenStable();
    expect(snackOpenSpy).toHaveBeenCalledWith('Erro remover', 'Fechar', { duration: 5000 });
  });

  it('should display empty state and snackbar when templates fail to load', async () => {
    listSpy.mockReturnValue(throwError(() => new Error('API indisponível')));

    const fixture = TestBed.createComponent(TemplatesPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Nenhum template encontrado',
    );
    expect(snackOpenSpy).toHaveBeenCalledWith('API indisponível', 'Fechar', { duration: 5000 });
  });

  it('should render loading progress bar while templates and supported types are pending', () => {
    const pendingList$ = new Subject<PagedModel<TemplateResponse>>();
    const pendingTypes$ = new Subject<SupportedDocumentType[]>();
    listSpy.mockReturnValueOnce(pendingList$.asObservable());
    supportedTypesSpy.mockReturnValueOnce(pendingTypes$.asObservable());

    const fixture = TestBed.createComponent(TemplatesPageComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).querySelector('mat-progress-bar')).toBeTruthy();

    // Open dialog before supported types resolve (hits empty fallback array)
    const newButton = fixture.debugElement.queryAll(By.directive(ActionButtonComponent))[0];
    newButton.triggerEventHandler('clicked', undefined);
    expect(dialogOpenSpy).toHaveBeenCalled();

    pendingList$.complete();
    pendingTypes$.complete();
  });
});
