package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class AuditLogRecord {

    private final String id;
    private final AuditEventType eventType;
    private final AuditLogStatus status;
    private final String requestId;
    private final String templateId;
    private final String templateCode;
    private final String templateName;
    private final TemplateType templateType;
    private final OutputFormat outputFormat;
    private final String fileName;
    private final Long sizeBytes;
    private final Long durationMs;
    private final Boolean storedCopy;
    private final String generatedDocumentId;
    private final String errorMessage;
    private final Instant createdAt;
}
