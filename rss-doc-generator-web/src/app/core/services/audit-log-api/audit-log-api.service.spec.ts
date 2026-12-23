import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AuditLogResponse, PagedModel } from '@core/models';
import { environment } from '@env/environment';
import { AuditLogApiService } from './audit-log-api.service';

describe('AuditLogApiService', () => {
  let service: AuditLogApiService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/audit-logs`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuditLogApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should list audit logs with default pagination parameters', () => {
    const mockPage: PagedModel<AuditLogResponse> = {
      content: [],
      page: { size: 20, number: 0, totalElements: 0, totalPages: 0 },
    };

    service.list().subscribe((result) => {
      expect(result).toEqual(mockPage);
    });

    const req = httpMock.expectOne(`${baseUrl}?page=0&size=20&sort=createdAt,desc`);
    expect(req.request.method).toBe('GET');
    req.flush(mockPage);
  });

  it('should send optional filters when provided', () => {
    const mockPage: PagedModel<AuditLogResponse> = {
      content: [],
      page: { size: 10, number: 1, totalElements: 0, totalPages: 0 },
    };

    service
      .list({
        eventType: 'DOCUMENT_GENERATED',
        status: 'SUCCESS',
        templateCode: ' contrato ',
        templateId: ' tpl-1 ',
        requestId: ' req-1 ',
        page: 1,
        size: 10,
        sort: 'createdAt,asc',
      })
      .subscribe((result) => {
        expect(result).toEqual(mockPage);
      });

    const req = httpMock.expectOne(
      `${baseUrl}?page=1&size=10&sort=createdAt,asc&eventType=DOCUMENT_GENERATED&status=SUCCESS&templateCode=contrato&templateId=tpl-1&requestId=req-1`,
    );
    expect(req.request.method).toBe('GET');
    req.flush(mockPage);
  });
});
