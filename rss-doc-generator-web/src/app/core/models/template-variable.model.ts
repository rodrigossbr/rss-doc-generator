import { VariableKind } from './variable-kind.model';

export interface TemplateVariable {
  name: string;
  kind: VariableKind;
  repeatable: boolean;
  fields: TemplateVariable[];
}
