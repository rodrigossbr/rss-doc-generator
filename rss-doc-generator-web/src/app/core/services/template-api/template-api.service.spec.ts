import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { environment } from '@env/environment';
import {
  PagedModel,
  TemplateExampleGuide,
  TemplateExamplePayload,
  TemplateResponse,
} from '@core/models';
import { TemplateApiService } from './template-api.service';

describe('TemplateApiService', () => {
  let service: TemplateApiService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/templates`;

  const mockTemplate: TemplateResponse = {
    id: 'tpl-1',
    code: 'contrato-padrao',
    name: 'Contrato Padrão',
    description: 'Modelo padrão',
    type: 'DOCX',
    originalFileName: 'contrato.docx',
    contentType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    size: 2048,
    variables: [],
    createdAt: '2026-12-15T10:00:00Z',
    updatedAt: '2026-12-15T10:00:00Z',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TemplateApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should list templates with type and search query params', async () => {
    const mockPage: PagedModel<TemplateResponse> = {
      content: [mockTemplate],
      page: { size: 20, number: 0, totalElements: 1, totalPages: 1 },
    };

    const promise = firstValueFrom(service.list({ type: 'DOCX', search: ' contrato ' }));
    const req = httpMock.expectOne(
      (r) =>
        r.url === baseUrl &&
        r.params.get('type') === 'DOCX' &&
        r.params.get('search') === 'contrato' &&
        r.params.get('page') === '0' &&
        r.params.get('size') === '20',
    );
    expect(req.request.method).toBe('GET');
    req.flush(mockPage);

    const result = await promise;
    expect(result.content).toEqual([mockTemplate]);
  });

  it('should upload a template as multipart FormData', async () => {
    const file = new File(['hello'], 'contrato.docx');

    const promise = firstValueFrom(
      service.upload({
        file,
        name: 'Contrato Padrão',
        code: 'contrato-padrao',
        description: 'Descrição',
      }),
    );

    const req = httpMock.expectOne(baseUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toBeInstanceOf(FormData);
    const body = req.request.body as FormData;
    expect(body.get('name')).toBe('Contrato Padrão');
    expect(body.get('code')).toBe('contrato-padrao');
    expect(body.get('file')).toBe(file);
    req.flush(mockTemplate);

    const result = await promise;
    expect(result.id).toBe('tpl-1');
  });

  it('should fetch example payload by id with outputFormat', async () => {
    const mockPayload: TemplateExamplePayload = {
      templateId: 'tpl-1',
      code: 'contrato-padrao',
      outputFormat: 'PDF',
      fileName: 'contrato-padrao',
      storeCopy: false,
      data: { cliente: 'Fulano' },
    };

    const promise = firstValueFrom(service.getExamplePayloadById('tpl-1', 'PDF'));
    const req = httpMock.expectOne(
      (r) => r.url === `${baseUrl}/tpl-1/example-payload` && r.params.get('outputFormat') === 'PDF',
    );
    expect(req.request.method).toBe('GET');
    req.flush(mockPayload);

    const result = await promise;
    expect(result).toEqual(mockPayload);
  });

  it('should fetch example guides and download sample file', async () => {
    const mockGuides: TemplateExampleGuide[] = [
      {
        type: 'HTML',
        engine: 'FreeMarker',
        fileName: 'exemplo-email.html',
        mediaType: 'text/html',
        downloadUrl: '/api/v1/templates/examples/HTML/download',
        summary: 'Template HTML',
        syntaxRules: [],
        sampleContent: '<p>${nome}</p>',
        sampleData: { nome: 'Teste' },
      },
    ];

    const guidesPromise = firstValueFrom(service.getExamples());
    const guidesReq = httpMock.expectOne(`${baseUrl}/examples`);
    expect(guidesReq.request.method).toBe('GET');
    guidesReq.flush(mockGuides);
    expect(await guidesPromise).toEqual(mockGuides);

    const blob = new Blob(['<p>${nome}</p>'], { type: 'text/html' });
    const downloadPromise = firstValueFrom(service.downloadExample('HTML', 'exemplo-email.html'));
    const downloadReq = httpMock.expectOne(`${baseUrl}/examples/HTML/download`);
    expect(downloadReq.request.method).toBe('GET');
    expect(downloadReq.request.responseType).toBe('blob');
    downloadReq.flush(blob, {
      headers: { 'Content-Disposition': 'attachment; filename="exemplo-email.html"' },
    });

    const downloaded = await downloadPromise;
    expect(downloaded.fileName).toBe('exemplo-email.html');
    expect(downloaded.blob).toBe(blob);
  });

  it('should delete template by id', async () => {
    const promise = firstValueFrom(service.delete('tpl-1'));
    const req = httpMock.expectOne(`${baseUrl}/tpl-1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);

    await expect(promise).resolves.toBeUndefined();
  });

  it('should list with defaults, getById, getByCode, update, downloadOriginal, and getExamplePayloadByCode', async () => {
    const mockPage: PagedModel<TemplateResponse> = {
      content: [mockTemplate],
      page: { size: 20, number: 0, totalElements: 1, totalPages: 1 },
    };

    const defaultListPromise = firstValueFrom(service.list());
    const defaultListReq = httpMock.expectOne((r) => r.url === baseUrl && !r.params.has('type'));
    defaultListReq.flush(mockPage);
    expect((await defaultListPromise).content).toHaveLength(1);

    const byIdPromise = firstValueFrom(service.getById('tpl-1'));
    httpMock.expectOne(`${baseUrl}/tpl-1`).flush(mockTemplate);
    expect((await byIdPromise).id).toBe('tpl-1');

    const byCodePromise = firstValueFrom(service.getByCode('contrato-padrao'));
    httpMock.expectOne(`${baseUrl}/code/contrato-padrao`).flush(mockTemplate);
    expect((await byCodePromise).code).toBe('contrato-padrao');

    // Upload sem code e sem description
    const file = new File(['abc'], 'a.docx');
    const minUploadPromise = firstValueFrom(service.upload({ file, name: 'Min' }));
    const minUploadReq = httpMock.expectOne(baseUrl);
    const minBody = minUploadReq.request.body as FormData;
    expect(minBody.has('code')).toBe(false);
    expect(minBody.has('description')).toBe(false);
    minUploadReq.flush(mockTemplate);
    await minUploadPromise;

    // Update completo e update somente nome
    const fullUpdatePromise = firstValueFrom(
      service.update('tpl-1', { file, name: 'Novo', code: 'novo', description: 'Desc' }),
    );
    const fullUpdateReq = httpMock.expectOne(`${baseUrl}/tpl-1`);
    expect(fullUpdateReq.request.method).toBe('PUT');
    expect((fullUpdateReq.request.body as FormData).get('file')).toBe(file);
    fullUpdateReq.flush(mockTemplate);
    await fullUpdatePromise;

    const minUpdatePromise = firstValueFrom(service.update('tpl-1', { name: 'Só nome' }));
    const minUpdateReq = httpMock.expectOne(`${baseUrl}/tpl-1`);
    expect((minUpdateReq.request.body as FormData).has('file')).toBe(false);
    minUpdateReq.flush(mockTemplate);
    await minUpdatePromise;

    // downloadOriginal
    const origBlob = new Blob(['orig']);
    const origPromise = firstValueFrom(service.downloadOriginal('tpl-1', 'orig.docx'));
    const origReq = httpMock.expectOne(`${baseUrl}/tpl-1/download`);
    origReq.flush(origBlob);
    expect((await origPromise).fileName).toBe('orig.docx');

    // getExamplePayloadById sem outputFormat e getExamplePayloadByCode com e sem outputFormat
    const mockPayload: TemplateExamplePayload = {
      templateId: 'tpl-1',
      code: 'contrato-padrao',
      outputFormat: 'DOCX',
      fileName: 'contrato-padrao',
      storeCopy: false,
      data: {},
    };
    const exIdPromise = firstValueFrom(service.getExamplePayloadById('tpl-1'));
    httpMock
      .expectOne(
        (r) => r.url === `${baseUrl}/tpl-1/example-payload` && !r.params.has('outputFormat'),
      )
      .flush(mockPayload);
    await exIdPromise;

    const exCodeWithFmt = firstValueFrom(service.getExamplePayloadByCode('contrato-padrao', 'PDF'));
    httpMock
      .expectOne(
        (r) =>
          r.url === `${baseUrl}/code/contrato-padrao/example-payload` &&
          r.params.get('outputFormat') === 'PDF',
      )
      .flush(mockPayload);
    await exCodeWithFmt;

    const exCodeNoFmt = firstValueFrom(service.getExamplePayloadByCode('contrato-padrao'));
    httpMock
      .expectOne(
        (r) =>
          r.url === `${baseUrl}/code/contrato-padrao/example-payload` &&
          !r.params.has('outputFormat'),
      )
      .flush(mockPayload);
    await exCodeNoFmt;
  });
});
