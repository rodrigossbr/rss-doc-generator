import { HttpHeaders, HttpResponse } from '@angular/common/http';
import { vi } from 'vitest';
import { FileDownloadUtil } from './file-download.util';

describe('FileDownloadUtil', () => {
  describe('extractFileName', () => {
    it('should decode RFC 5987 UTF-8 filename*', () => {
      const header = "attachment; filename*=UTF-8''relatorio%20mensal%20%C3%BAltimo.pdf";
      expect(FileDownloadUtil.extractFileName(header, 'fallback.pdf')).toBe(
        'relatorio mensal último.pdf',
      );
    });

    it('should return raw trimmed filename* when URI decoding fails', () => {
      const header = "attachment; filename*=UTF-8''bad%E0%A4%A.pdf";
      expect(FileDownloadUtil.extractFileName(header, 'fallback.pdf')).toBe('bad%E0%A4%A.pdf');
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

    it('should fallback to empty Blob when response body is null', () => {
      const response = new HttpResponse<Blob>({ body: null });
      const result = FileDownloadUtil.toDownloadedFile(response, 'vazio.bin');
      expect(result.blob.size).toBe(0);
      expect(result.fileName).toBe('vazio.bin');
      expect(result.storedDocumentId).toBeNull();
    });
  });

  describe('triggerBrowserDownload', () => {
    it('should create object URL, click anchor, and revoke URL after timeout', () => {
      vi.useFakeTimers();
      const createSpy = vi.spyOn(URL, 'createObjectURL').mockReturnValue('blob:mock-url');
      const revokeSpy = vi.spyOn(URL, 'revokeObjectURL').mockImplementation(() => undefined);
      const clickSpy = vi
        .spyOn(HTMLAnchorElement.prototype, 'click')
        .mockImplementation(() => undefined);

      try {
        FileDownloadUtil.triggerBrowserDownload(new Blob(['abc']), 'doc.pdf');
        expect(createSpy).toHaveBeenCalledTimes(1);
        expect(clickSpy).toHaveBeenCalledTimes(1);
        vi.advanceTimersByTime(1000);
        expect(revokeSpy).toHaveBeenCalledWith('blob:mock-url');
      } finally {
        vi.useRealTimers();
        vi.restoreAllMocks();
      }
    });
  });

  describe('formatBytes', () => {
    it('should format byte values into readable units', () => {
      expect(FileDownloadUtil.formatBytes(0)).toBe('0 B');
      expect(FileDownloadUtil.formatBytes(512)).toBe('512 B');
      expect(FileDownloadUtil.formatBytes(1024)).toBe('1.0 KB');
      expect(FileDownloadUtil.formatBytes(1536)).toBe('1.5 KB');
      expect(FileDownloadUtil.formatBytes(1024 * 120)).toBe('120 KB');
      expect(FileDownloadUtil.formatBytes(1024 * 1024 * 2.5)).toBe('2.5 MB');
      expect(FileDownloadUtil.formatBytes(1024 * 1024 * 1024 * 2)).toBe('2.0 GB');
      expect(FileDownloadUtil.formatBytes(-1)).toBe('0 B');
      expect(FileDownloadUtil.formatBytes(Number.NaN)).toBe('0 B');
    });
  });

  describe('fileToDataUri', () => {
    it('should read file into a base64 data URI', async () => {
      const file = new File(['hello'], 'logo.png', { type: 'image/png' });
      const dataUri = await FileDownloadUtil.fileToDataUri(file);
      expect(dataUri).toContain('data:image/png;base64,');
    });

    it('should reject when FileReader produces a non-string result or errors', async () => {
      const OriginalFileReader = globalThis.FileReader;

      class NonStringFileReader {
        public result: string | ArrayBuffer | null = new ArrayBuffer(2);
        public onload: (() => void) | null = null;
        public onerror: (() => void) | null = null;
        public readAsDataURL(): void {
          this.onload?.();
        }
      }

      class FailingFileReader {
        public result: string | ArrayBuffer | null = null;
        public onload: (() => void) | null = null;
        public onerror: (() => void) | null = null;
        public readAsDataURL(): void {
          this.onerror?.();
        }
      }

      try {
        globalThis.FileReader = NonStringFileReader as unknown as typeof FileReader;
        await expect(FileDownloadUtil.fileToDataUri(new File(['a'], 'a.png'))).rejects.toThrow(
          'Formato de leitura de imagem inválido.',
        );

        globalThis.FileReader = FailingFileReader as unknown as typeof FileReader;
        await expect(FileDownloadUtil.fileToDataUri(new File(['a'], 'a.png'))).rejects.toThrow(
          'Falha ao ler a imagem selecionada.',
        );
      } finally {
        globalThis.FileReader = OriginalFileReader;
      }
    });
  });
});
