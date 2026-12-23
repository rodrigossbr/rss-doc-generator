package br.com.rss.docgenerator.adapters.in.rest.mappers;

import br.com.rss.docgenerator.adapters.in.rest.request.AuditLogFilterRequest;
import br.com.rss.docgenerator.adapters.in.rest.response.AuditLogResponse;
import br.com.rss.docgenerator.core.domain.AuditLogFilter;
import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Component;

@Component
public class AuditLogRestMapper {

    public AuditLogFilter toFilter(AuditLogFilterRequest request) {
        if (request == null) {
            return new AuditLogFilter(null, null, null, null, null);
        }
        return new AuditLogFilter(
                request.getEventType(),
                request.getStatus(),
                request.getTemplateCode(),
                request.getTemplateId(),
                request.getRequestId()
        );
    }

    public AuditLogResponse toResponse(AuditLogRecord record) {
        return new AuditLogResponse(
                record.getId(),
                record.getEventType(),
                record.getStatus(),
                record.getRequestId(),
                record.getTemplateId(),
                record.getTemplateCode(),
                record.getTemplateName(),
                record.getTemplateType(),
                record.getOutputFormat(),
                record.getFileName(),
                record.getSizeBytes(),
                record.getDurationMs(),
                record.getStoredCopy(),
                record.getGeneratedDocumentId(),
                record.getErrorMessage(),
                record.getCreatedAt()
        );
    }

    public PagedModel<AuditLogResponse> toPagedModel(Page<AuditLogRecord> page) {
        return new PagedModel<>(page.map(this::toResponse));
    }
}
