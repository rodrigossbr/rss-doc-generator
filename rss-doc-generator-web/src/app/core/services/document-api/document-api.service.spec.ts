import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { environment } from '@env/environment';
import {
  GeneratedDocumentResponse,
  PagedModel,
  RetentionPolicyResponse,
  SupportedDocumentType,
} from '@core/models';
import { DocumentApiService } from './document-api.service';

describe('DocumentApiService', () => {
  let service: DocumentApiService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/documents`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(DocumentApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should fetch supported document types', async () => {
    const mockTypes: SupportedDocumentType[] = [
      {
        type: 'DOCX',
        extension: 'docx',
        mediaType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        defaultOutputFormat: 'DOCX',
        supportedOutputFormats: ['DOCX', 'PDF'],
      },
    ];

    const promise = firstValueFrom(service.getSupportedTypes());
    const req = httpMock.expectOne(`${baseUrl}/supported-types`);
    expect(req.request.method).toBe('GET');
    req.flush(mockTypes);

    const result = await promise;
    expect(result).toEqual(mockTypes);
  });

  it('should fetch active retention policy', async () => {
    const mockPolicy: RetentionPolicyResponse = {
      generatedDocumentsDays: 30,
      generatedDocumentsAutoCleanupEnabled: true,
      auditLogsDays: 90,
      auditLogsAutoCleanupEnabled: true,
      cleanupCron: '0 0 3 * * *',
      batchSize: 500,
    };

    const promise = firstValueFrom(service.getRetentionPolicy());
    const req = httpMock.expectOne(`${baseUrl}/retention-policy`);
    expect(req.request.method).toBe('GET');
    req.flush(mockPolicy);

    const result = await promise;
    expect(result).toEqual(mockPolicy);
  });

  it('should post generate request and parse download headers', async () => {
    const blob = new Blob(['pdf-bytes'], { type: 'application/pdf' });

    const promise = firstValueFrom(
      service.generate({
        code: 'contrato-padrao',
        outputFormat: 'PDF',
        fileName: 'contrato',
        storeCopy: true,
        data: { cliente: 'Maria' },
      }),
    );

    const req = httpMock.expectOne(`${baseUrl}/generate`);
    expect(req.request.method).toBe('POST');
    expect(req.request.responseType).toBe('blob');
    req.flush(blob, {
      headers: {
        'Content-Disposition': 'attachment; filename="contrato.pdf"',
        'X-Generated-Document-Id': 'gen-999',
      },
    });

    const result = await promise;
    expect(result.fileName).toBe('contrato.pdf');
    expect(result.storedDocumentId).toBe('gen-999');
    expect(result.blob).toBe(blob);
  });

  it('should use .pdf fallback extension when generating PDFA with pdfUa', async () => {
    const blob = new Blob(['pdfa-bytes'], { type: 'application/pdf' });

    const promise = firstValueFrom(
      service.generate({
        code: 'portaria',
        outputFormat: 'PDFA',
        pdfUa: true,
        data: { numero: '001/2026' },
      }),
    );

    const req = httpMock.expectOne(`${baseUrl}/generate`);
    expect(req.request.body).toEqual({
      code: 'portaria',
      outputFormat: 'PDFA',
      pdfUa: true,
      data: { numero: '001/2026' },
    });
    req.flush(blob);

    const result = await promise;
    expect(result.fileName).toBe('portaria.pdf');
  });

  it('should list history with pagination and optional filters', async () => {
    const mockPage: PagedModel<GeneratedDocumentResponse> = {
      content: [],
      page: { size: 10, number: 1, totalElements: 0, totalPages: 0 },
    };

    const promise = firstValueFrom(
      service.listHistory({ code: '  contrato  ', page: 1, size: 10 }),
    );

    const req = httpMock.expectOne(
      (r) =>
        r.url === baseUrl &&
        r.params.get('code') === 'contrato' &&
        r.params.get('page') === '1' &&
        r.params.get('size') === '10' &&
        r.params.get('sort') === 'createdAt,desc',
    );
    expect(req.request.method).toBe('GET');
    req.flush(mockPage);

    const result = await promise;
    expect(result).toEqual(mockPage);
  });

  it('should download stored document as blob', async () => {
    const blob = new Blob(['stored'], { type: 'application/pdf' });

    const promise = firstValueFrom(service.downloadStored('doc-1', 'fallback.pdf'));
    const req = httpMock.expectOne(`${baseUrl}/doc-1/download`);
    expect(req.request.method).toBe('GET');
    expect(req.request.responseType).toBe('blob');
    req.flush(blob, {
      headers: { 'Content-Disposition': 'attachment; filename="salvo.pdf"' },
    });

    const result = await promise;
    expect(result.fileName).toBe('salvo.pdf');
    expect(result.blob).toBe(blob);
  });

  it('should delete stored document', async () => {
    const promise = firstValueFrom(service.deleteStored('doc-1'));
    const req = httpMock.expectOne(`${baseUrl}/doc-1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);

    await expect(promise).resolves.toBeUndefined();
  });

  it('should handle default fallback filename and templateId history filter', async () => {
    const blob = new Blob(['bin']);
    const genPromise = firstValueFrom(service.generate({ templateId: 'tpl-1', data: {} }));
    httpMock.expectOne(`${baseUrl}/generate`).flush(blob);
    expect((await genPromise).fileName).toBe('documento.bin');

    const mockPage: PagedModel<GeneratedDocumentResponse> = {
      content: [],
      page: { size: 20, number: 0, totalElements: 0, totalPages: 0 },
    };

    const byTplPromise = firstValueFrom(service.listHistory({ templateId: ' tpl-1 ' }));
    httpMock
      .expectOne((r) => r.url === baseUrl && r.params.get('templateId') === 'tpl-1')
      .flush(mockPage);
    await byTplPromise;

    const defaultPromise = firstValueFrom(service.listHistory());
    httpMock
      .expectOne((r) => r.url === baseUrl && !r.params.has('code') && !r.params.has('templateId'))
      .flush(mockPage);
    await defaultPromise;
  });
});
