import { TestBed } from '@angular/core/testing';
import { GeneratedDocumentResponse, PagedModel } from '@core/models';
import { DocumentApiService } from '@core/services';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { HistoryPageComponent } from './history-page.component';

describe('HistoryPageComponent', () => {
  const mockHistory: PagedModel<GeneratedDocumentResponse> = {
    content: [
      {
        id: 'doc-1',
        templateId: 'tpl-1',
        code: 'contrato-padrao',
        templateName: 'Contrato Padrão',
        templateType: 'DOCX',
        outputFormat: 'PDF',
        fileName: 'contrato-final.pdf',
        contentType: 'application/pdf',
        size: 2048,
        inputData: { cliente: 'Carlos' },
        createdAt: '2026-12-15T12:00:00Z',
      },
    ],
    page: { size: 20, number: 0, totalElements: 1, totalPages: 1 },
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HistoryPageComponent],
      providers: [
        {
          provide: DocumentApiService,
          useValue: {
            listHistory: vi.fn().mockReturnValue(of(mockHistory)),
          },
        },
      ],
    }).compileComponents();
  });

  it('should load and render stored documents table', async () => {
    const fixture = TestBed.createComponent(HistoryPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Histórico de Documentos');
    expect(text).toContain('contrato-final.pdf');
    expect(text).toContain('contrato-padrao');
  });
});
