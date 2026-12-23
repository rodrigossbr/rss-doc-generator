package br.com.rss.docgenerator.core.domain;

public record RetentionPolicy(
        int generatedDocumentsDays,
        int auditLogsDays,
        String cleanupCron,
        int batchSize
) {

    public boolean isGeneratedDocumentsAutoCleanupEnabled() {
        return generatedDocumentsDays > 0;
    }

    public boolean isAuditLogsAutoCleanupEnabled() {
        return auditLogsDays > 0;
    }
}
