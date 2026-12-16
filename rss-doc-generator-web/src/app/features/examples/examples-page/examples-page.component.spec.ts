import { TestBed } from '@angular/core/testing';
import { TemplateExampleGuide } from '@core/models';
import { TemplateApiService } from '@core/services';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { ExamplesPageComponent } from './examples-page.component';

describe('ExamplesPageComponent', () => {
  const mockGuides: TemplateExampleGuide[] = [
    {
      type: 'HTML',
      engine: 'FreeMarker',
      fileName: 'exemplo.html',
      mediaType: 'text/html',
      downloadUrl: '/api/v1/templates/examples/HTML/download',
      summary: 'Template HTML para e-mails.',
      syntaxRules: [{ syntax: '${nome}', description: 'Variável simples' }],
      sampleContent: '<h1>${nome}</h1>',
      sampleData: { nome: 'Maria' },
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ExamplesPageComponent],
      providers: [
        {
          provide: TemplateApiService,
          useValue: {
            getExamples: vi.fn().mockReturnValue(of(mockGuides)),
          },
        },
      ],
    }).compileComponents();
  });

  it('should load and display template example guides', async () => {
    const fixture = TestBed.createComponent(ExamplesPageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Exemplos & Sintaxe de Templates');
    expect(text).toContain('HTML');
    expect(text).toContain('FreeMarker');
    expect(text).toContain('exemplo.html');
  });
});
