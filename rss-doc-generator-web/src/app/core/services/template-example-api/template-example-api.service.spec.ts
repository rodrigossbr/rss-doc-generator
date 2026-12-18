import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { environment } from '@env/environment';
import { TemplateExampleGuide } from '@core/models';
import { TemplateExampleApiService } from './template-example-api.service';

describe('TemplateExampleApiService', () => {
  let service: TemplateExampleApiService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/template-examples`;

  const mockGuide: TemplateExampleGuide = {
    type: 'HTML',
    engine: 'FreeMarker',
    fileName: 'exemplo-email.html',
    mediaType: 'text/html',
    downloadUrl: '/api/v1/template-examples/HTML/download',
    summary: 'Template HTML',
    syntaxRules: [],
    sampleContent: '<p>${nome}</p>',
    sampleData: { nome: 'Teste' },
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TemplateExampleApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should list all template example guides', async () => {
    const promise = firstValueFrom(service.list());
    const req = httpMock.expectOne(baseUrl);
    expect(req.request.method).toBe('GET');
    req.flush([mockGuide]);

    expect(await promise).toEqual([mockGuide]);
  });

  it('should fetch a template example guide by type', async () => {
    const promise = firstValueFrom(service.getByType('HTML'));
    const req = httpMock.expectOne(`${baseUrl}/HTML`);
    expect(req.request.method).toBe('GET');
    req.flush(mockGuide);

    expect(await promise).toEqual(mockGuide);
  });

  it('should download a sample template file as Blob', async () => {
    const blob = new Blob(['<p>${nome}</p>'], { type: 'text/html' });
    const promise = firstValueFrom(service.download('HTML', 'exemplo-email.html'));
    const req = httpMock.expectOne(`${baseUrl}/HTML/download`);
    expect(req.request.method).toBe('GET');
    expect(req.request.responseType).toBe('blob');
    req.flush(blob, {
      headers: { 'Content-Disposition': 'attachment; filename="exemplo-email.html"' },
    });

    const downloaded = await promise;
    expect(downloaded.fileName).toBe('exemplo-email.html');
    expect(downloaded.blob).toBe(blob);
  });
});
