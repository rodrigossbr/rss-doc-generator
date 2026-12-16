import { LineEnding } from './line-ending.model';
import { OutputFormat } from './output-format.model';
import { TextEncoding } from './text-encoding.model';

export interface GenerateDocumentRequest {
  templateId?: string;
  code?: string;
  outputFormat?: OutputFormat;
  fileName?: string;
  storeCopy?: boolean;
  pdfUa?: boolean;
  charset?: TextEncoding;
  lineEnding?: LineEnding;
  data: Record<string, unknown>;
}
