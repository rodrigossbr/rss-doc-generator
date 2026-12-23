import { AuditEventType } from './audit-event-type.model';
import { AuditLogStatus } from './audit-log-status.model';
import { OutputFormat } from './output-format.model';
import { TemplateType } from './template-type.model';

export interface AuditLogResponse {
  id: string;
  eventType: AuditEventType;
  status: AuditLogStatus;
  requestId: string | null;
  templateId: string | null;
  templateCode: string | null;
  templateName: string | null;
  templateType: TemplateType | null;
  outputFormat: OutputFormat | null;
  fileName: string | null;
  sizeBytes: number | null;
  durationMs: number | null;
  storedCopy: boolean | null;
  generatedDocumentId: string | null;
  errorMessage: string | null;
  createdAt: string;
}
