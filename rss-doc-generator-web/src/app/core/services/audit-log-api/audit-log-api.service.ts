import { HttpClient, HttpParams } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AuditLogListParams, AuditLogResponse, PagedModel } from '@core/models';
import { environment } from '@env/environment';

@Service()
export class AuditLogApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/audit-logs`;

  public list(params: AuditLogListParams = {}): Observable<PagedModel<AuditLogResponse>> {
    let httpParams = new HttpParams()
      .set('page', String(params.page ?? 0))
      .set('size', String(params.size ?? 20))
      .set('sort', params.sort ?? 'createdAt,desc');

    if (params.eventType) {
      httpParams = httpParams.set('eventType', params.eventType);
    }
    if (params.status) {
      httpParams = httpParams.set('status', params.status);
    }
    if (params.templateCode?.trim()) {
      httpParams = httpParams.set('templateCode', params.templateCode.trim());
    }
    if (params.templateId?.trim()) {
      httpParams = httpParams.set('templateId', params.templateId.trim());
    }
    if (params.requestId?.trim()) {
      httpParams = httpParams.set('requestId', params.requestId.trim());
    }

    return this.http.get<PagedModel<AuditLogResponse>>(this.baseUrl, { params: httpParams });
  }
}
