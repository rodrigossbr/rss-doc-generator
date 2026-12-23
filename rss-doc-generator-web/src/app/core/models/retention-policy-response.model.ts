export interface RetentionPolicyResponse {
  generatedDocumentsDays: number;
  generatedDocumentsAutoCleanupEnabled: boolean;
  auditLogsDays: number;
  auditLogsAutoCleanupEnabled: boolean;
  cleanupCron: string;
  batchSize: number;
}
