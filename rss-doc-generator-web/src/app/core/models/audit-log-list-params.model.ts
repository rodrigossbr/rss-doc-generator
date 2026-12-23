import { AuditEventType } from './audit-event-type.model';
import { AuditLogStatus } from './audit-log-status.model';

export interface AuditLogListParams {
  eventType?: AuditEventType | '';
  status?: AuditLogStatus | '';
  templateCode?: string;
  templateId?: string;
  requestId?: string;
  page?: number;
  size?: number;
  sort?: string;
}
