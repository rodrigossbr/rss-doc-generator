import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { PagedModel, SupportedDocumentType, TemplateResponse } from '@core/models';
import { DocumentApiService, TemplateApiService } from '@core/services';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { TemplatesPageComponent } from './templates-page.component';

describe('TemplatesPageComponent', () => {
  const mockTemplates: PagedModel<TemplateResponse> = {
    content: [
      {
        id: 'tpl-1',
        code: 'proposta-comercial',
        name: 'Proposta Comercial',
        description: 'Modelo comercial',
        type: 'DOCX',
        originalFileName: 'proposta.docx',
        contentType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        size: 3072,
        variables: [{ name: 'empresa', kind: 'TEXT', repeatable: false, fields: [] }],
        createdAt: '2026-12-15T10:00:00Z',
        updatedAt: '2026-12-15T10:00:00Z',
      },
    ],
    page: { size: 20, number: 0, totalElements: 1, totalPages: 1 },
  };

  const mockTypes: SupportedDocumentType[] = [
    {
      type: 'DOCX',
      extension: 'docx',
      mediaType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      defaultOutputFormat: 'DOCX',
      supportedOutputFormats: ['DOCX', 'PDF'],
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TemplatesPageComponent],
      providers: [
        provideRouter([]),
        {
          provide: DocumentApiService,
          useValue: {
            getSupportedTypes: vi.fn().mockReturnValue(of(mockTypes)),
          },
        },
        {
          provide: TemplateApiService,
          useValue: {
            list: vi.fn().mockReturnValue(of(mockTemplates)),
          },
        },
      ],
    }).compileComponents();
  });

  it('should load and display templates table with extracted variables', async () => {
    const fixture = TestBed.createComponent(TemplatesPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Templates');
    expect(text).toContain('Proposta Comercial');
    expect(text).toContain('proposta-comercial');
    expect(text).toContain('empresa');
  });
});
