import { TemplateType } from './template-type.model';

export interface TemplateListParams {
  type?: TemplateType | null;
  search?: string | null;
  page?: number;
  size?: number;
  sort?: string;
}
