import { TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { provideRssI18nTranslate } from '@rssbr/i18n-translate';
import { DOC_GEN_I18N_CONFIG } from '@core';
import { GeneratedDocumentResponse } from '@core/models';
import { vi } from 'vitest';
import { AuditDataDialogComponent } from './audit-data-dialog.component';

describe('AuditDataDialogComponent', () => {
  const closeSpy = vi.fn();
  const mockDoc: GeneratedDocumentResponse = {
    id: 'doc-1',
    templateId: 'tpl-1',
    code: 'contrato-padrao',
    templateName: 'Contrato Padrão',
    templateType: 'DOCX',
    outputFormat: 'PDF',
    fileName: 'contrato.pdf',
    contentType: 'application/pdf',
    size: 4096,
    inputData: { cliente: 'Ana Silva' },
    createdAt: '2026-12-15T12:00:00Z',
  };

  beforeEach(async () => {
    closeSpy.mockReset();
    await TestBed.configureTestingModule({
      imports: [AuditDataDialogComponent],
      providers: [
        provideRssI18nTranslate(DOC_GEN_I18N_CONFIG),
        { provide: MAT_DIALOG_DATA, useValue: mockDoc },
        { provide: MatDialogRef, useValue: { close: closeSpy } },
      ],
    }).compileComponents();
  });

  it('should display file name, template code, and formatted inputData JSON', async () => {
    const fixture = TestBed.createComponent(AuditDataDialogComponent);
    fixture.detectChanges();
    await fixture.whenStable();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('contrato.pdf');
    expect(text).toContain('contrato-padrao');
    expect(text).toContain('Ana Silva');

    const closeBtn = (fixture.nativeElement as HTMLElement).querySelector('button');
    closeBtn?.click();
    expect(closeSpy).toHaveBeenCalledTimes(1);
  });
});
