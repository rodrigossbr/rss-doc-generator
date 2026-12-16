import { SyntaxRule } from './syntax-rule.model';
import { TemplateType } from './template-type.model';

export interface TemplateExampleGuide {
  type: TemplateType;
  engine: string;
  fileName: string;
  mediaType: string;
  downloadUrl: string;
  summary: string;
  syntaxRules: SyntaxRule[];
  sampleContent: string | null;
  sampleData: Record<string, unknown>;
}
