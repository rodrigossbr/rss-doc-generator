import { HttpClient, HttpParams } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '@env/environment';
import {
  DocumentListParams,
  DownloadedFileResult,
  GenerateDocumentRequest,
  GeneratedDocumentResponse,
  PagedModel,
  RetentionPolicyResponse,
  SupportedDocumentType,
} from '@core/models';
import { FileDownloadUtil } from '@core/utils';

@Service()
export class DocumentApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/documents`;

  public getSupportedTypes(): Observable<SupportedDocumentType[]> {
    return this.http.get<SupportedDocumentType[]>(`${this.baseUrl}/supported-types`);
  }

  public getRetentionPolicy(): Observable<RetentionPolicyResponse> {
    return this.http.get<RetentionPolicyResponse>(`${this.baseUrl}/retention-policy`);
  }

  public generate(request: GenerateDocumentRequest): Observable<DownloadedFileResult> {
    const ext =
      request.outputFormat === 'PDFA' ? 'pdf' : (request.outputFormat ?? 'bin').toLowerCase();
    const baseName = request.fileName?.trim()
      ? request.fileName.trim()
      : request.code?.trim()
        ? request.code.trim()
        : 'documento';
    const fallback = `${baseName}.${ext}`;

    return this.http
      .post(`${this.baseUrl}/generate`, request, {
        observe: 'response',
        responseType: 'blob',
      })
      .pipe(map((res) => FileDownloadUtil.toDownloadedFile(res, fallback)));
  }

  public listHistory(
    params: DocumentListParams = {},
  ): Observable<PagedModel<GeneratedDocumentResponse>> {
    let httpParams = new HttpParams()
      .set('page', String(params.page ?? 0))
      .set('size', String(params.size ?? 20))
      .set('sort', params.sort ?? 'createdAt,desc');

    if (params.templateId?.trim()) {
      httpParams = httpParams.set('templateId', params.templateId.trim());
    }
    if (params.code?.trim()) {
      httpParams = httpParams.set('code', params.code.trim());
    }

    return this.http.get<PagedModel<GeneratedDocumentResponse>>(this.baseUrl, {
      params: httpParams,
    });
  }

  public downloadStored(id: string, fallbackFileName: string): Observable<DownloadedFileResult> {
    return this.http
      .get(`${this.baseUrl}/${encodeURIComponent(id)}/download`, {
        observe: 'response',
        responseType: 'blob',
      })
      .pipe(map((res) => FileDownloadUtil.toDownloadedFile(res, fallbackFileName)));
  }

  public deleteStored(id: string): Observable<void> {
    return this.http.delete(`${this.baseUrl}/${encodeURIComponent(id)}`).pipe(map(() => undefined));
  }
}
