import { HttpResponse } from '@angular/common/http';
import { DownloadedFileResult } from '@core/models';

export class FileDownloadUtil {
  public static extractFileName(contentDisposition: string | null, fallback: string): string {
    if (!contentDisposition) {
      return fallback;
    }

    const utf8Match = /filename\*=UTF-8''([^;\n]+)/i.exec(contentDisposition);
    if (utf8Match?.[1]) {
      try {
        return decodeURIComponent(utf8Match[1].trim());
      } catch {
        return utf8Match[1].trim();
      }
    }

    const asciiMatch = /filename="?([^";\n]+)"?/i.exec(contentDisposition);
    if (asciiMatch?.[1]) {
      return asciiMatch[1].trim();
    }

    return fallback;
  }

  public static toDownloadedFile(
    response: HttpResponse<Blob>,
    fallbackFileName: string,
  ): DownloadedFileResult {
    const blob = response.body ?? new Blob();
    const fileName = FileDownloadUtil.extractFileName(
      response.headers.get('Content-Disposition'),
      fallbackFileName,
    );
    const storedDocumentId = response.headers.get('X-Generated-Document-Id');
    return { blob, fileName, storedDocumentId };
  }

  public static triggerBrowserDownload(blob: Blob, fileName: string): void {
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.download = fileName;
    document.body.appendChild(anchor);
    anchor.click();
    document.body.removeChild(anchor);
    setTimeout(() => {
      URL.revokeObjectURL(url);
    }, 1000);
  }

  public static formatBytes(bytes: number): string {
    if (!Number.isFinite(bytes) || bytes < 0) {
      return '0 B';
    }
    if (bytes < 1024) {
      return `${bytes} B`;
    }
    const units = ['KB', 'MB', 'GB'];
    let value = bytes / 1024;
    let unitIndex = 0;
    while (value >= 1024 && unitIndex < units.length - 1) {
      value /= 1024;
      unitIndex++;
    }
    return `${value.toFixed(value >= 100 ? 0 : 1)} ${units[unitIndex]}`;
  }

  public static fileToDataUri(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => {
        if (typeof reader.result === 'string') {
          resolve(reader.result);
        } else {
          reject(new Error('Formato de leitura de imagem inválido.'));
        }
      };
      reader.onerror = () => {
        reject(new Error('Falha ao ler a imagem selecionada.'));
      };
      reader.readAsDataURL(file);
    });
  }
}
