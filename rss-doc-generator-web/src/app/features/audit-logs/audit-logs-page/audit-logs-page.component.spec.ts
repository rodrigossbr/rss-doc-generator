import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { PageEvent } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { AuditLogResponse, PagedModel, RetentionPolicyResponse } from '@core/models';
import { AuditLogApiService, DocumentApiService } from '@core/services';
import { ActionButtonComponent, IconButtonComponent } from '@shared';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { AuditLogsPageComponent } from './audit-logs-page.component';

describe('AuditLogsPageComponent', () => {
  const sampleLogs: AuditLogResponse[] = [
    {
      id: 'log-1',
      eventType: 'TEMPLATE_CREATED',
      status: 'SUCCESS',
      requestId: 'req-001',
      templateId: 'tpl-1',
      templateCode: 'contrato-padrao',
      templateName: 'Contrato Padrão',
      templateType: 'DOCX',
      outputFormat: null,
      fileName: 'contrato.docx',
      sizeBytes: 2048,
      durationMs: null,
      storedCopy: null,
      generatedDocumentId: null,
      errorMessage: null,
      createdAt: '2026-12-22T17:00:00Z',
    },
    {
      id: 'log-2',
      eventType: 'TEMPLATE_UPDATED',
      status: 'SUCCESS',
      requestId: null,
      templateId: 'tpl-1',
      templateCode: 'contrato-padrao',
      templateName: 'Contrato Padrão v2',
      templateType: 'DOCX',
      outputFormat: null,
      fileName: 'contrato-v2.docx',
      sizeBytes: null,
      durationMs: null,
      storedCopy: null,
      generatedDocumentId: null,
      errorMessage: null,
      createdAt: '2026-12-22T17:01:00Z',
    },
    {
      id: 'log-3',
      eventType: 'TEMPLATE_DELETED',
      status: 'SUCCESS',
      requestId: 'req-003',
      templateId: 'tpl-2',
      templateCode: 'obsoleto',
      templateName: 'Modelo Antigo',
      templateType: 'TXT',
      outputFormat: null,
      fileName: 'antigo.txt',
      sizeBytes: 512,
      durationMs: null,
      storedCopy: null,
      generatedDocumentId: null,
      errorMessage: null,
      createdAt: '2026-12-22T17:02:00Z',
    },
    {
      id: 'log-4',
      eventType: 'DOCUMENT_GENERATED',
      status: 'SUCCESS',
      requestId: 'req-004',
      templateId: 'tpl-1',
      templateCode: 'contrato-padrao',
      templateName: 'Contrato Padrão',
      templateType: 'DOCX',
      outputFormat: 'PDF',
      fileName: 'contrato-joao.pdf',
      sizeBytes: 15360,
      durationMs: 145,
      storedCopy: true,
      generatedDocumentId: 'doc-99',
      errorMessage: null,
      createdAt: '2026-12-22T17:03:00Z',
    },
    {
      id: 'log-5',
      eventType: 'DOCUMENT_GENERATION_FAILED',
      status: 'ERROR',
      requestId: 'req-005',
      templateId: 'tpl-1',
      templateCode: 'contrato-padrao',
      templateName: 'Contrato Padrão',
      templateType: 'DOCX',
      outputFormat: 'PDFA',
      fileName: null,
      sizeBytes: null,
      durationMs: 32,
      storedCopy: false,
      generatedDocumentId: null,
      errorMessage: 'Gotenberg indisponível',
      createdAt: '2026-12-22T17:04:00Z',
    },
  ];

  const mockRetentionPolicy: RetentionPolicyResponse = {
    generatedDocumentsDays: 0,
    generatedDocumentsAutoCleanupEnabled: false,
    auditLogsDays: 90,
    auditLogsAutoCleanupEnabled: true,
    cleanupCron: '0 0 3 * * *',
    batchSize: 500,
  };

  const flushMicrotasks = async (): Promise<void> => {
    await new Promise<void>((resolve) => {
      setTimeout(resolve, 0);
    });
  };

  const setup = async (
    options: { logs?: AuditLogResponse[]; error?: Error; retentionError?: Error } = {},
  ) => {
    const items = options.logs ?? sampleLogs;
    const listSpy = options.error
      ? vi.fn().mockReturnValue(throwError(() => options.error))
      : vi.fn().mockReturnValue(
          of<PagedModel<AuditLogResponse>>({
            content: items,
            page: { size: 20, number: 0, totalElements: items.length, totalPages: 1 },
          }),
        );
    const retentionSpy = options.retentionError
      ? vi.fn().mockReturnValue(throwError(() => options.retentionError))
      : vi.fn().mockReturnValue(of(mockRetentionPolicy));
    const snackOpenSpy = vi.fn();

    await TestBed.configureTestingModule({
      imports: [AuditLogsPageComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        { provide: AuditLogApiService, useValue: { list: listSpy } },
        { provide: DocumentApiService, useValue: { getRetentionPolicy: retentionSpy } },
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: { open: snackOpenSpy } })
      .compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');

    const fixture = TestBed.createComponent(AuditLogsPageComponent);
    fixture.detectChanges();
    await flushMicrotasks();
    await fixture.whenStable();
    fixture.detectChanges();

    return { fixture, listSpy, snackOpenSpy };
  };

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should render all event types, statuses, copy badges, errors, filter, paginate, and copy requestId', async () => {
    const { fixture, listSpy, snackOpenSpy } = await setup();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Logs de Auditoria');
    expect(text).toContain('Limpeza automática ativa • retenção de 90 dias');
    expect(text).toContain('Template criado');
    expect(text).toContain('Template atualizado');
    expect(text).toContain('Template excluído');
    expect(text).toContain('Documento gerado');
    expect(text).toContain('Falha na geração');
    expect(text).toContain('Cópia salva');
    expect(text).toContain('Sem cópia');
    expect(text).toContain('Gotenberg indisponível');

    // Refresh, Filter, Clear buttons
    const actionButtons = fixture.debugElement.queryAll(By.directive(ActionButtonComponent));
    actionButtons[0].triggerEventHandler('clicked', undefined); // Atualizar
    await flushMicrotasks();

    const instance = fixture.componentInstance as unknown as {
      filterModel: { set: (value: Record<string, unknown>) => void };
      onPageChange: (event: PageEvent) => void;
      formatSize: (bytes: number | null) => string;
    };
    expect(instance.formatSize(null)).toBe('—');

    instance.filterModel.set({
      eventType: 'DOCUMENT_GENERATED',
      status: 'SUCCESS',
      templateCode: 'contrato',
    });
    actionButtons[1].triggerEventHandler('clicked', undefined); // Filtrar
    await flushMicrotasks();
    expect(listSpy).toHaveBeenLastCalledWith({
      eventType: 'DOCUMENT_GENERATED',
      status: 'SUCCESS',
      templateCode: 'contrato',
      page: 0,
      size: 20,
    });

    const pageEvent = Object.assign(new PageEvent(), { pageIndex: 1, pageSize: 10, length: 50 });
    instance.onPageChange(pageEvent);
    await flushMicrotasks();
    expect(listSpy).toHaveBeenLastCalledWith({
      eventType: 'DOCUMENT_GENERATED',
      status: 'SUCCESS',
      templateCode: 'contrato',
      page: 1,
      size: 10,
    });

    actionButtons[2].triggerEventHandler('clicked', undefined); // Limpar
    await flushMicrotasks();
    expect(listSpy).toHaveBeenLastCalledWith({
      eventType: '',
      status: '',
      templateCode: '',
      page: 0,
      size: 10,
    });

    // Copy requestId success and error
    const writeTextSpy = vi.fn().mockResolvedValueOnce(undefined);
    Object.defineProperty(navigator, 'clipboard', {
      value: { writeText: writeTextSpy },
      configurable: true,
    });
    const copyBtns = fixture.debugElement.queryAll(By.directive(IconButtonComponent));
    copyBtns[0].triggerEventHandler('clicked', undefined);
    await flushMicrotasks();
    expect(writeTextSpy).toHaveBeenCalledWith('req-001');
    expect(snackOpenSpy).toHaveBeenCalledWith('Request ID copiado!', 'OK', { duration: 2500 });

    writeTextSpy.mockRejectedValueOnce(new Error('denied'));
    copyBtns[0].triggerEventHandler('clicked', undefined);
    await flushMicrotasks();
    expect(snackOpenSpy).toHaveBeenCalledWith('Não foi possível copiar o Request ID.', 'Fechar', {
      duration: 3000,
    });
  });

  it('should render empty state and display snackbar when loading logs fails', async () => {
    const { fixture, snackOpenSpy } = await setup({
      error: new Error('API offline'),
      retentionError: new Error('API offline'),
    });

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Nenhum log encontrado');
    expect(snackOpenSpy).toHaveBeenCalledWith('API offline', 'Fechar', { duration: 5000 });
  });
});
