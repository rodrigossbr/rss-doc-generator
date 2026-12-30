import { TestBed } from '@angular/core/testing';
import { provideRssI18nTranslate, RssI18nTranslateService } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { RetentionPolicyResponse } from '@core/models';
import { RetentionNoticeComponent, RetentionNoticeScope } from './retention-notice.component';

describe('RetentionNoticeComponent', () => {
  const createComponent = async (
    scope: RetentionNoticeScope,
    policy: RetentionPolicyResponse | null = null,
    storeCopyEnabled = false,
  ) => {
    await TestBed.configureTestingModule({
      imports: [RetentionNoticeComponent],
      providers: [provideRssI18nTranslate(DOC_GEN_I18N_CONFIG)],
    }).compileComponents();
    await TestBed.inject(RssI18nTranslateService).setLang('pt');

    const fixture = TestBed.createComponent(RetentionNoticeComponent);
    fixture.componentRef.setInput('scope', scope);
    fixture.componentRef.setInput('policy', policy);
    fixture.componentRef.setInput('storeCopyEnabled', storeCopyEnabled);
    fixture.detectChanges();
    return fixture;
  };

  afterEach(() => {
    TestBed.resetTestingModule();
  });

  it('should render history notices for null, enabled (singular & plural), and disabled policies', async () => {
    const fallbackFixture = await createComponent('history', null);
    expect((fallbackFixture.nativeElement as HTMLElement).textContent).toContain(
      'Regra de remoção das cópias armazenadas',
    );
    expect(
      (fallbackFixture.nativeElement as HTMLElement).querySelector('.tone-neutral'),
    ).toBeTruthy();

    TestBed.resetTestingModule();
    const activeOneDay = await createComponent('history', {
      generatedDocumentsDays: 1,
      generatedDocumentsAutoCleanupEnabled: true,
      auditLogsDays: 90,
      auditLogsAutoCleanupEnabled: true,
      cleanupCron: '0 0 3 * * *',
      batchSize: 500,
    });
    const activeText = (activeOneDay.nativeElement as HTMLElement).textContent;
    expect(activeText).toContain('retenção de 1 dia');
    expect(activeText).toContain('0 0 3 * * *');
    expect((activeOneDay.nativeElement as HTMLElement).querySelector('.tone-info')).toBeTruthy();

    TestBed.resetTestingModule();
    const disabledFixture = await createComponent('history', {
      generatedDocumentsDays: 0,
      generatedDocumentsAutoCleanupEnabled: false,
      auditLogsDays: 90,
      auditLogsAutoCleanupEnabled: true,
      cleanupCron: '0 0 3 * * *',
      batchSize: 500,
    });
    const disabledText = (disabledFixture.nativeElement as HTMLElement).textContent;
    expect(disabledText).toContain('Remoção automática desativada');
    expect(disabledText).toContain('APP_RETENTION_GENERATED_DOCUMENTS_DAYS = 0');
    expect((disabledFixture.nativeElement as HTMLElement).querySelector('.tone-warn')).toBeTruthy();
  });

  it('should render audit-logs notices for null, enabled, and disabled policies', async () => {
    const fallbackFixture = await createComponent('audit-logs', null);
    expect((fallbackFixture.nativeElement as HTMLElement).textContent).toContain(
      'Regra de remoção dos logs de auditoria',
    );

    TestBed.resetTestingModule();
    const activeFixture = await createComponent('audit-logs', {
      generatedDocumentsDays: 0,
      generatedDocumentsAutoCleanupEnabled: false,
      auditLogsDays: 90,
      auditLogsAutoCleanupEnabled: true,
      cleanupCron: '0 0 3 * * *',
      batchSize: 500,
    });
    expect((activeFixture.nativeElement as HTMLElement).textContent).toContain(
      'retenção de 90 dias',
    );

    TestBed.resetTestingModule();
    const disabledFixture = await createComponent('audit-logs', {
      generatedDocumentsDays: 0,
      generatedDocumentsAutoCleanupEnabled: false,
      auditLogsDays: 0,
      auditLogsAutoCleanupEnabled: false,
      cleanupCron: '0 0 3 * * *',
      batchSize: 500,
    });
    expect((disabledFixture.nativeElement as HTMLElement).textContent).toContain(
      'APP_RETENTION_AUDIT_LOGS_DAYS = 0',
    );
  });

  it('should render generator notices for storeCopy off and on under all retention states', async () => {
    const offWithAudit = await createComponent(
      'generator',
      {
        generatedDocumentsDays: 0,
        generatedDocumentsAutoCleanupEnabled: false,
        auditLogsDays: 90,
        auditLogsAutoCleanupEnabled: true,
        cleanupCron: '0 0 3 * * *',
        batchSize: 500,
      },
      false,
    );
    expect((offWithAudit.nativeElement as HTMLElement).textContent).toContain(
      'Sem gravação de cópia (modo leve)',
    );
    expect((offWithAudit.nativeElement as HTMLElement).textContent).toContain(
      'mantidos por 90 dias',
    );

    TestBed.resetTestingModule();
    const offWithoutPolicy = await createComponent('generator', null, false);
    expect((offWithoutPolicy.nativeElement as HTMLElement).textContent).toContain(
      'registrados nos Logs de Auditoria.',
    );

    TestBed.resetTestingModule();
    const onWithoutPolicy = await createComponent('generator', null, true);
    expect((onWithoutPolicy.nativeElement as HTMLElement).textContent).toContain(
      'Cópia será armazenada no Histórico (GridFS)',
    );

    TestBed.resetTestingModule();
    const onAutoCleanup = await createComponent(
      'generator',
      {
        generatedDocumentsDays: 30,
        generatedDocumentsAutoCleanupEnabled: true,
        auditLogsDays: 90,
        auditLogsAutoCleanupEnabled: true,
        cleanupCron: '0 0 3 * * *',
        batchSize: 500,
      },
      true,
    );
    expect((onAutoCleanup.nativeElement as HTMLElement).textContent).toContain(
      'remoção automática após 30 dias',
    );

    TestBed.resetTestingModule();
    const onPermanent = await createComponent(
      'generator',
      {
        generatedDocumentsDays: 0,
        generatedDocumentsAutoCleanupEnabled: false,
        auditLogsDays: 90,
        auditLogsAutoCleanupEnabled: true,
        cleanupCron: '0 0 3 * * *',
        batchSize: 500,
      },
      true,
    );
    expect((onPermanent.nativeElement as HTMLElement).textContent).toContain(
      'sem remoção automática',
    );
  });
});
