package br.com.rss.docgenerator.adapters.in.rest.response;

import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;

public record AuditLogResponse(
        String id,
        AuditEventType eventType,
        AuditLogStatus status,
        String requestId,
        String templateId,
        String templateCode,
        String templateName,
        TemplateType templateType,
        OutputFormat outputFormat,
        String fileName,
        Long sizeBytes,
        Long durationMs,
        Boolean storedCopy,
        String generatedDocumentId,
        String errorMessage,
        Instant createdAt
) {
}
