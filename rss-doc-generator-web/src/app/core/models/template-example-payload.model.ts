import { OutputFormat } from './output-format.model';

export interface TemplateExamplePayload {
  templateId: string;
  code: string;
  outputFormat: OutputFormat;
  fileName: string;
  storeCopy: boolean;
  data: Record<string, unknown>;
}
