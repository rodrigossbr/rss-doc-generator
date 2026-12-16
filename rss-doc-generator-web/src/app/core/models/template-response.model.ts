import { TemplateType } from './template-type.model';
import { TemplateVariable } from './template-variable.model';

export interface TemplateResponse {
  id: string;
  code: string;
  name: string;
  description: string | null;
  type: TemplateType;
  originalFileName: string;
  contentType: string;
  size: number;
  variables: TemplateVariable[];
  createdAt: string;
  updatedAt: string;
}
