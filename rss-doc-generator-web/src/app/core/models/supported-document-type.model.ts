import { OutputFormat } from './output-format.model';
import { TemplateType } from './template-type.model';

export interface SupportedDocumentType {
  type: TemplateType;
  extension: string;
  mediaType: string;
  defaultOutputFormat: OutputFormat;
  supportedOutputFormats: OutputFormat[];
}
