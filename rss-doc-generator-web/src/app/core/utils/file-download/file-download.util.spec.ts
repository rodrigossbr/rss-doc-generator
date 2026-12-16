import { HttpHeaders, HttpResponse } from '@angular/common/http';
import { FileDownloadUtil } from './file-download.util';

describe('FileDownloadUtil', () => {
  describe('extractFileName', () => {
    it('should decode RFC 5987 UTF-8 filename*', () => {
      const header = "attachment; filename*=UTF-8''relatorio%20mensal%20%C3%BAltimo.pdf";
      expect(FileDownloadUtil.extractFileName(header, 'fallback.pdf')).toBe(
        'relatorio mensal último.pdf',
      );
    });

    it('should extract quoted ASCII filename', () => {
      const header = 'attachment; filename="contrato-cliente.docx"';
      expect(FileDownloadUtil.extractFileName(header, 'fallback.docx')).toBe(
        'contrato-cliente.docx',
      );
    });

    it('should extract unquoted ASCII filename', () => {
      const header = 'attachment; filename=planilha.xlsx';
      expect(FileDownloadUtil.extractFileName(header, 'fallback.xlsx')).toBe('planilha.xlsx');
    });

    it('should return fallback when header is null or missing filename', () => {
      expect(FileDownloadUtil.extractFileName(null, 'padrao.txt')).toBe('padrao.txt');
      expect(FileDownloadUtil.extractFileName('inline', 'padrao.txt')).toBe('padrao.txt');
    });
  });

  describe('toDownloadedFile', () => {
    it('should extract blob, filename, and storedDocumentId header', () => {
      const blob = new Blob(['conteudo'], { type: 'text/plain' });
      const headers = new HttpHeaders({
        'Content-Disposition': 'attachment; filename="saida.txt"',
        'X-Generated-Document-Id': 'doc-123',
      });
      const response = new HttpResponse({ body: blob, headers });

      const result = FileDownloadUtil.toDownloadedFile(response, 'fallback.txt');
      expect(result.blob).toBe(blob);
      expect(result.fileName).toBe('saida.txt');
      expect(result.storedDocumentId).toBe('doc-123');
    });
  });

  describe('formatBytes', () => {
    it('should format byte values into readable units', () => {
      expect(FileDownloadUtil.formatBytes(0)).toBe('0 B');
      expect(FileDownloadUtil.formatBytes(512)).toBe('512 B');
      expect(FileDownloadUtil.formatBytes(1024)).toBe('1.0 KB');
      expect(FileDownloadUtil.formatBytes(1536)).toBe('1.5 KB');
      expect(FileDownloadUtil.formatBytes(1024 * 1024 * 2.5)).toBe('2.5 MB');
      expect(FileDownloadUtil.formatBytes(-1)).toBe('0 B');
    });
  });
});
