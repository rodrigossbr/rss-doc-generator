import { OutputFormat } from './output-format.model';
import { TemplateType } from './template-type.model';

export interface GeneratedDocumentResponse {
  id: string;
  templateId: string;
  code: string;
  templateName: string;
  templateType: TemplateType;
  outputFormat: OutputFormat;
  fileName: string;
  contentType: string;
  size: number;
  inputData: Record<string, unknown>;
  createdAt: string;
}
