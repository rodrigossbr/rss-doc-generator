import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '@env/environment';
import {
  DownloadedFileResult,
  OutputFormat,
  PagedModel,
  TemplateExampleGuide,
  TemplateExamplePayload,
  TemplateListParams,
  TemplateResponse,
  TemplateType,
  UpdateTemplatePayload,
  UploadTemplatePayload,
} from '@core/models';
import { FileDownloadUtil } from '@core/utils';

@Injectable({ providedIn: 'root' })
export class TemplateApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/templates`;

  public list(params: TemplateListParams = {}): Observable<PagedModel<TemplateResponse>> {
    let httpParams = new HttpParams()
      .set('page', String(params.page ?? 0))
      .set('size', String(params.size ?? 20))
      .set('sort', params.sort ?? 'createdAt,desc');

    if (params.type) {
      httpParams = httpParams.set('type', params.type);
    }
    if (params.search?.trim()) {
      httpParams = httpParams.set('search', params.search.trim());
    }

    return this.http.get<PagedModel<TemplateResponse>>(this.baseUrl, { params: httpParams });
  }

  public getById(id: string): Observable<TemplateResponse> {
    return this.http.get<TemplateResponse>(`${this.baseUrl}/${encodeURIComponent(id)}`);
  }

  public getByCode(code: string): Observable<TemplateResponse> {
    return this.http.get<TemplateResponse>(`${this.baseUrl}/code/${encodeURIComponent(code)}`);
  }

  public upload(payload: UploadTemplatePayload): Observable<TemplateResponse> {
    const formData = new FormData();
    formData.append('file', payload.file);
    formData.append('name', payload.name);
    if (payload.code?.trim()) {
      formData.append('code', payload.code.trim());
    }
    if (payload.description?.trim()) {
      formData.append('description', payload.description.trim());
    }
    return this.http.post<TemplateResponse>(this.baseUrl, formData);
  }

  public update(id: string, payload: UpdateTemplatePayload): Observable<TemplateResponse> {
    const formData = new FormData();
    if (payload.file) {
      formData.append('file', payload.file);
    }
    formData.append('name', payload.name);
    if (payload.code?.trim()) {
      formData.append('code', payload.code.trim());
    }
    if (payload.description !== undefined) {
      formData.append('description', payload.description.trim());
    }
    return this.http.put<TemplateResponse>(`${this.baseUrl}/${encodeURIComponent(id)}`, formData);
  }

  public downloadOriginal(id: string, fallbackFileName: string): Observable<DownloadedFileResult> {
    return this.http
      .get(`${this.baseUrl}/${encodeURIComponent(id)}/download`, {
        observe: 'response',
        responseType: 'blob',
      })
      .pipe(map((res) => FileDownloadUtil.toDownloadedFile(res, fallbackFileName)));
  }

  public delete(id: string): Observable<void> {
    return this.http.delete(`${this.baseUrl}/${encodeURIComponent(id)}`).pipe(map(() => undefined));
  }

  public getExamplePayloadById(
    id: string,
    outputFormat?: OutputFormat,
  ): Observable<TemplateExamplePayload> {
    let params = new HttpParams();
    if (outputFormat) {
      params = params.set('outputFormat', outputFormat);
    }
    return this.http.get<TemplateExamplePayload>(
      `${this.baseUrl}/${encodeURIComponent(id)}/example-payload`,
      { params },
    );
  }

  public getExamplePayloadByCode(
    code: string,
    outputFormat?: OutputFormat,
  ): Observable<TemplateExamplePayload> {
    let params = new HttpParams();
    if (outputFormat) {
      params = params.set('outputFormat', outputFormat);
    }
    return this.http.get<TemplateExamplePayload>(
      `${this.baseUrl}/code/${encodeURIComponent(code)}/example-payload`,
      { params },
    );
  }

  public getExamples(): Observable<TemplateExampleGuide[]> {
    return this.http.get<TemplateExampleGuide[]>(`${this.baseUrl}/examples`);
  }

  public downloadExample(
    type: TemplateType,
    fallbackFileName: string,
  ): Observable<DownloadedFileResult> {
    return this.http
      .get(`${this.baseUrl}/examples/${encodeURIComponent(type)}/download`, {
        observe: 'response',
        responseType: 'blob',
      })
      .pipe(map((res) => FileDownloadUtil.toDownloadedFile(res, fallbackFileName)));
  }
}
