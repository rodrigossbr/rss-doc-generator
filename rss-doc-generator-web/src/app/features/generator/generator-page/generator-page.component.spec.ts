import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import {
  PagedModel,
  SupportedDocumentType,
  TemplateExamplePayload,
  TemplateResponse,
} from '@core/models';
import { DocumentApiService, TemplateApiService } from '@core/services';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { GeneratorPageComponent } from './generator-page.component';

describe('GeneratorPageComponent', () => {
  const mockTemplate: TemplateResponse = {
    id: 'tpl-1',
    code: 'contrato-padrao',
    name: 'Contrato Padrão',
    description: 'Contrato',
    type: 'DOCX',
    originalFileName: 'contrato.docx',
    contentType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    size: 1024,
    variables: [{ name: 'cliente', kind: 'TEXT', repeatable: false, fields: [] }],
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

  const mockPage: PagedModel<TemplateResponse> = {
    content: [mockTemplate],
    page: { size: 100, number: 0, totalElements: 1, totalPages: 1 },
  };

  const mockExample: TemplateExamplePayload = {
    templateId: 'tpl-1',
    code: 'contrato-padrao',
    outputFormat: 'DOCX',
    fileName: 'contrato-padrao',
    storeCopy: false,
    data: { cliente: 'João' },
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GeneratorPageComponent],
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
            list: vi.fn().mockReturnValue(of(mockPage)),
            getExamplePayloadById: vi.fn().mockReturnValue(of(mockExample)),
          },
        },
      ],
    }).compileComponents();
  });

  it('should load initial template, variables, and example JSON payload', async () => {
    const fixture = TestBed.createComponent(GeneratorPageComponent);
    fixture.detectChanges();
    await new Promise<void>((resolve) => {
      setTimeout(resolve, 0);
    });
    await fixture.whenStable();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Gerar Documento');
    expect(text).toContain('contrato-padrao');
    expect(text).toContain('cliente');
  });

  it('should show PDF/UA option when PDFA output format is selected and encoding options for CSV', async () => {
    const fixture = TestBed.createComponent(GeneratorPageComponent);
    fixture.detectChanges();
    await new Promise<void>((resolve) => {
      setTimeout(resolve, 0);
    });
    await fixture.whenStable();

    const instance = fixture.componentInstance as unknown as {
      generatorModel: {
        update: (fn: (prev: Record<string, unknown>) => Record<string, unknown>) => void;
      };
    };

    instance.generatorModel.update((prev) => ({ ...prev, outputFormat: 'PDFA' }));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Acessibilidade PDF/UA');

    instance.generatorModel.update((prev) => ({ ...prev, outputFormat: 'CSV' }));
    fixture.detectChanges();
    const csvText = (fixture.nativeElement as HTMLElement).textContent;
    expect(csvText).toContain('Codificação (charset)');
    expect(csvText).toContain('Quebra de linha');
  });
});
