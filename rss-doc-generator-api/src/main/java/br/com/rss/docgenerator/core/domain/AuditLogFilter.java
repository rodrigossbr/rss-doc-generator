package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;

public record AuditLogFilter(
        AuditEventType eventType,
        AuditLogStatus status,
        String templateCode,
        String templateId,
        String requestId
) {
}
