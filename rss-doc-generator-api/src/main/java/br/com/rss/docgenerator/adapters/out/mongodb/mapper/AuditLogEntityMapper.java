package br.com.rss.docgenerator.adapters.out.mongodb.mapper;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.AuditLogEntity;
import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import org.springframework.stereotype.Component;

@Component
public class AuditLogEntityMapper {

    public AuditLogEntity toEntity(AuditLogRecord record) {
        return AuditLogEntity.builder()
                .id(record.getId())
                .eventType(record.getEventType())
                .status(record.getStatus())
                .requestId(record.getRequestId())
                .templateId(record.getTemplateId())
                .templateCode(record.getTemplateCode())
                .templateName(record.getTemplateName())
                .templateType(record.getTemplateType())
                .outputFormat(record.getOutputFormat())
                .fileName(record.getFileName())
                .sizeBytes(record.getSizeBytes())
                .durationMs(record.getDurationMs())
                .storedCopy(record.getStoredCopy())
                .generatedDocumentId(record.getGeneratedDocumentId())
                .errorMessage(record.getErrorMessage())
                .createdAt(record.getCreatedAt())
                .build();
    }

    public AuditLogRecord toDomain(AuditLogEntity entity) {
        return AuditLogRecord.builder()
                .id(entity.getId())
                .eventType(entity.getEventType())
                .status(entity.getStatus())
                .requestId(entity.getRequestId())
                .templateId(entity.getTemplateId())
                .templateCode(entity.getTemplateCode())
                .templateName(entity.getTemplateName())
                .templateType(entity.getTemplateType())
                .outputFormat(entity.getOutputFormat())
                .fileName(entity.getFileName())
                .sizeBytes(entity.getSizeBytes())
                .durationMs(entity.getDurationMs())
                .storedCopy(entity.getStoredCopy())
                .generatedDocumentId(entity.getGeneratedDocumentId())
                .errorMessage(entity.getErrorMessage())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
