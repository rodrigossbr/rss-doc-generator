import { OutputFormat } from './output-format.model';

export interface GenerateDocumentRequest {
  templateId?: string;
  code?: string;
  outputFormat?: OutputFormat;
  fileName?: string;
  storeCopy?: boolean;
  data: Record<string, unknown>;
}
