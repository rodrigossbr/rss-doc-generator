package br.com.rss.docgenerator.adapters.out.mongodb.entity;

import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "audit_logs")
@CompoundIndex(name = "idx_audit_eventType_createdAt", def = "{'eventType': 1, 'createdAt': -1}")
@CompoundIndex(name = "idx_audit_templateCode_createdAt", def = "{'templateCode': 1, 'createdAt': -1}")
@CompoundIndex(name = "idx_audit_status_createdAt", def = "{'status': 1, 'createdAt': -1}")
public class AuditLogEntity {

    @Id
    private String id;

    @Indexed
    private AuditEventType eventType;

    @Indexed
    private AuditLogStatus status;

    @Indexed
    private String requestId;

    @Indexed
    private String templateId;

    @Indexed
    private String templateCode;

    private String templateName;
    private TemplateType templateType;
    private OutputFormat outputFormat;
    private String fileName;
    private Long sizeBytes;
    private Long durationMs;
    private Boolean storedCopy;
    private String generatedDocumentId;
    private String errorMessage;

    @Indexed
    @CreatedDate
    private Instant createdAt;
}
