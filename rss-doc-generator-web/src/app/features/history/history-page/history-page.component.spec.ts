import { TestBed } from '@angular/core/testing';
import { MatDialog } from '@angular/material/dialog';
import { MatPaginator } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { By } from '@angular/platform-browser';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { GeneratedDocumentResponse, PagedModel, RetentionPolicyResponse } from '@core/models';
import { DocumentApiService } from '@core/services';
import { FileDownloadUtil } from '@core/utils';
import { ActionButtonComponent, IconButtonComponent, SearchInputComponent } from '@shared';
import { Subject, of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { HistoryPageComponent } from './history-page.component';

describe('HistoryPageComponent', () => {
  const mockRecord: GeneratedDocumentResponse = {
    id: 'doc-1',
    templateId: 'tpl-1',
    code: 'contrato-padrao',
    templateName: 'Contrato Padrão',
    templateType: 'DOCX',
    outputFormat: 'PDF',
    fileName: 'contrato-joao.pdf',
    contentType: 'application/pdf',
    size: 8192,
    inputData: { cliente: 'João' },
    createdAt: '2026-12-15T14:30:00Z',
  };

  const mockPage: PagedModel<GeneratedDocumentResponse> = {
    content: [mockRecord],
    page: { size: 20, number: 0, totalElements: 1, totalPages: 1 },
  };

  const mockPolicy: RetentionPolicyResponse = {
    generatedDocumentsDays: 0,
    generatedDocumentsAutoCleanupEnabled: false,
    auditLogsDays: 90,
    auditLogsAutoCleanupEnabled: true,
    cleanupCron: '0 0 3 * * *',
    batchSize: 500,
  };

  const listHistorySpy = vi.fn();
  const getRetentionPolicySpy = vi.fn();
  const downloadStoredSpy = vi.fn();
  const deleteStoredSpy = vi.fn();
  const dialogOpenSpy = vi.fn();
  const snackBarOpenSpy = vi.fn();

  beforeEach(async () => {
    listHistorySpy.mockReset().mockReturnValue(of(mockPage));
    getRetentionPolicySpy.mockReset().mockReturnValue(of(mockPolicy));
    downloadStoredSpy.mockReset();
    deleteStoredSpy.mockReset();
    dialogOpenSpy.mockReset();
    snackBarOpenSpy.mockReset();

    await TestBed.configureTestingModule({
      imports: [HistoryPageComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        {
          provide: DocumentApiService,
          useValue: {
            listHistory: listHistorySpy,
            getRetentionPolicy: getRetentionPolicySpy,
            downloadStored: downloadStoredSpy,
            deleteStored: deleteStoredSpy,
          },
        },
      ],
    })
      .overrideProvider(MatDialog, { useValue: { open: dialogOpenSpy } })
      .overrideProvider(MatSnackBar, { useValue: { open: snackBarOpenSpy } })
      .compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should render table and handle refresh, filter, paginate, audit, download, and remove actions', async () => {
    const triggerDownloadSpy = vi
      .spyOn(FileDownloadUtil, 'triggerBrowserDownload')
      .mockImplementation(() => undefined);

    const fixture = TestBed.createComponent(HistoryPageComponent);
    fixture.detectChanges();
    await new Promise<void>((resolve) => {
      setTimeout(resolve, 0);
    });
    await fixture.whenStable();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Histórico de Documentos');
    expect(text).toContain('Remoção automática desativada');
    expect(text).toContain('contrato-joao.pdf');
    expect(text).toContain('contrato-padrao');

    // Refresh & filter buttons + search input submitted
    const actionButtons = fixture.debugElement.queryAll(By.directive(ActionButtonComponent));
    actionButtons[0].triggerEventHandler('clicked', new MouseEvent('click'));
    actionButtons[1].triggerEventHandler('clicked', new MouseEvent('click'));
    fixture.debugElement.query(By.directive(SearchInputComponent)).triggerEventHandler('submitted');

    // Paginação
    fixture.debugElement
      .query(By.directive(MatPaginator))
      .triggerEventHandler('page', { pageIndex: 1, pageSize: 10, length: 20 });
    fixture.detectChanges();
    await fixture.whenStable();

    const iconButtons = fixture.debugElement.queryAll(By.directive(IconButtonComponent));
    // 0: openAuditData, 1: download, 2: remove
    iconButtons[0].triggerEventHandler('clicked', new MouseEvent('click'));
    expect(dialogOpenSpy).toHaveBeenCalledTimes(1);

    // Download sucesso e erro
    downloadStoredSpy.mockReturnValueOnce(
      of({ blob: new Blob(['pdf']), fileName: 'contrato-joao.pdf', storedDocumentId: 'doc-1' }),
    );
    iconButtons[1].triggerEventHandler('clicked', new MouseEvent('click'));
    await fixture.whenStable();
    expect(triggerDownloadSpy).toHaveBeenCalledTimes(1);

    downloadStoredSpy.mockReturnValueOnce(throwError(() => new Error('Erro download')));
    iconButtons[1].triggerEventHandler('clicked', new MouseEvent('click'));
    await fixture.whenStable();
    expect(snackBarOpenSpy).toHaveBeenCalledWith('Erro download', 'Fechar', { duration: 5000 });

    // Remove cancelado
    dialogOpenSpy.mockReturnValueOnce({ afterClosed: () => of(false) });
    iconButtons[2].triggerEventHandler('clicked', new MouseEvent('click'));
    await fixture.whenStable();
    expect(deleteStoredSpy).not.toHaveBeenCalled();

    // Remove confirmado com sucesso
    dialogOpenSpy.mockReturnValueOnce({ afterClosed: () => of(true) });
    deleteStoredSpy.mockReturnValueOnce(of(undefined));
    iconButtons[2].triggerEventHandler('clicked', new MouseEvent('click'));
    await fixture.whenStable();
    expect(deleteStoredSpy).toHaveBeenCalledWith('doc-1');
    expect(snackBarOpenSpy).toHaveBeenCalledWith('Cópia removida com sucesso.', 'OK', {
      duration: 3000,
    });

    // Remove confirmado com erro
    dialogOpenSpy.mockReturnValueOnce({ afterClosed: () => of(true) });
    deleteStoredSpy.mockReturnValueOnce(throwError(() => new Error('Erro delete')));
    iconButtons[2].triggerEventHandler('clicked', new MouseEvent('click'));
    await fixture.whenStable();
    expect(snackBarOpenSpy).toHaveBeenCalledWith('Erro delete', 'Fechar', { duration: 5000 });
  });

  it('should show empty state and notify snackbar when history load fails', async () => {
    listHistorySpy.mockReturnValueOnce(throwError(() => new Error('Falha ao listar histórico')));
    getRetentionPolicySpy.mockReturnValueOnce(throwError(() => new Error('Falha retenção')));

    const fixture = TestBed.createComponent(HistoryPageComponent);
    fixture.detectChanges();
    await new Promise<void>((resolve) => {
      setTimeout(resolve, 0);
    });
    await fixture.whenStable();
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Nenhuma cópia armazenada',
    );
    expect(snackBarOpenSpy).toHaveBeenCalledWith('Falha ao listar histórico', 'Fechar', {
      duration: 5000,
    });
  });

  it('should render loading progress bar while history request is pending', () => {
    const pending$ = new Subject<PagedModel<GeneratedDocumentResponse>>();
    listHistorySpy.mockReturnValueOnce(pending$.asObservable());

    const fixture = TestBed.createComponent(HistoryPageComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).querySelector('mat-progress-bar')).toBeTruthy();
    pending$.complete();
  });
});
