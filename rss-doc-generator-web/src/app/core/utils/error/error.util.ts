import { HttpErrorResponse } from '@angular/common/http';
import { ProblemDetail } from '@core/models';

export class ErrorUtil {
  private constructor() {}

  public static async extractErrorMessage(err: unknown, fallback: string): Promise<string> {
    if (!(err instanceof HttpErrorResponse)) {
      return err instanceof Error ? err.message : fallback;
    }

    if (err.status === 0) {
      return 'Não foi possível conectar à API. Verifique se o backend (rss-doc-generator-api) está rodando.';
    }

    let body: unknown = err.error;
    if (body instanceof Blob) {
      try {
        const text = await body.text();
        body = JSON.parse(text);
      } catch {
        return fallback;
      }
    }

    if (body && typeof body === 'object') {
      const problem = body as ProblemDetail;
      if (problem.errors && problem.errors.length > 0) {
        return problem.errors.join(' • ');
      }
      if (problem.detail) {
        return problem.detail;
      }
      if (problem.title) {
        return problem.title;
      }
    }

    return fallback;
  }
}
