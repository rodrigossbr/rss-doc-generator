import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '@env/environment';
import { DownloadedFileResult, TemplateExampleGuide, TemplateType } from '@core/models';
import { FileDownloadUtil } from '@core/utils';

@Injectable({ providedIn: 'root' })
export class TemplateExampleApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/template-examples`;

  public list(): Observable<TemplateExampleGuide[]> {
    return this.http.get<TemplateExampleGuide[]>(this.baseUrl);
  }

  public getByType(type: TemplateType): Observable<TemplateExampleGuide> {
    return this.http.get<TemplateExampleGuide>(`${this.baseUrl}/${encodeURIComponent(type)}`);
  }

  public download(
    type: TemplateType,
    fallbackFileName: string,
  ): Observable<DownloadedFileResult> {
    return this.http
      .get(`${this.baseUrl}/${encodeURIComponent(type)}/download`, {
        observe: 'response',
        responseType: 'blob',
      })
      .pipe(map((res) => FileDownloadUtil.toDownloadedFile(res, fallbackFileName)));
  }
}
