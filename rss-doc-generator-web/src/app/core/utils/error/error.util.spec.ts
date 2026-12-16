import { HttpErrorResponse } from '@angular/common/http';
import { ErrorUtil } from './error.util';

describe('ErrorUtil', () => {
  it('should return connection message when HTTP status is 0', async () => {
    const err = new HttpErrorResponse({ status: 0 });
    const message = await ErrorUtil.extractErrorMessage(err, 'Erro genérico');
    expect(message).toContain('Não foi possível conectar à API');
  });

  it('should join validation errors from ProblemDetail', async () => {
    const err = new HttpErrorResponse({
      status: 400,
      error: {
        title: 'Erro de validação',
        errors: ['code: obrigatório', 'outputFormat: inválido'],
      },
    });
    const message = await ErrorUtil.extractErrorMessage(err, 'Erro genérico');
    expect(message).toBe('code: obrigatório • outputFormat: inválido');
  });

  it('should extract detail from Blob ProblemDetail response', async () => {
    const blob = new Blob([JSON.stringify({ detail: 'Template não encontrado.' })], {
      type: 'application/problem+json',
    });
    const err = new HttpErrorResponse({ status: 404, error: blob });
    const message = await ErrorUtil.extractErrorMessage(err, 'Erro genérico');
    expect(message).toBe('Template não encontrado.');
  });

  it('should return fallback for unknown error payload', async () => {
    const err = new HttpErrorResponse({ status: 500, error: null });
    const message = await ErrorUtil.extractErrorMessage(err, 'Falha inesperada');
    expect(message).toBe('Falha inesperada');
  });
});
