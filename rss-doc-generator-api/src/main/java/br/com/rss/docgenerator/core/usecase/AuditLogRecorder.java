package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.ports.out.AuditLogPersistenceOutputPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

/**
 * Grava logs de auditoria em modo best-effort: falhas de persistência de auditoria
 * nunca interrompem o fluxo principal de templates ou geração de documentos.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogRecorder {

    private static final String MDC_REQUEST_ID_KEY = "requestId";
    private static final int MAX_ERROR_MESSAGE_LENGTH = 500;

    private final AuditLogPersistenceOutputPort auditLogPersistencePort;

    public void recordTemplateEvent(AuditEventType eventType, DocumentTemplate template) {
        if (template == null) {
            return;
        }
        AuditLogRecord record = AuditLogRecord.builder()
                .eventType(eventType)
                .status(AuditLogStatus.SUCCESS)
                .requestId(currentRequestId())
                .templateId(template.getId())
                .templateCode(template.getCode())
                .templateName(template.getName())
                .templateType(template.getType())
                .fileName(template.getOriginalFileName())
                .sizeBytes(template.getSize())
                .build();
        saveSafely(record);
    }

    public void recordDocumentGenerated(
            DocumentTemplate template,
            OutputFormat outputFormat,
            String fileName,
            long sizeBytes,
            long durationMs,
            boolean storedCopy,
            String generatedDocumentId) {
        AuditLogRecord record = AuditLogRecord.builder()
                .eventType(AuditEventType.DOCUMENT_GENERATED)
                .status(AuditLogStatus.SUCCESS)
                .requestId(currentRequestId())
                .templateId(template.getId())
                .templateCode(template.getCode())
                .templateName(template.getName())
                .templateType(template.getType())
                .outputFormat(outputFormat)
                .fileName(fileName)
                .sizeBytes(sizeBytes)
                .durationMs(durationMs)
                .storedCopy(storedCopy)
                .generatedDocumentId(generatedDocumentId)
                .build();
        saveSafely(record);
    }

    public void recordDocumentGenerationFailed(
            DocumentTemplate template,
            OutputFormat outputFormat,
            long durationMs,
            boolean storedCopy,
            String errorMessage) {
        AuditLogRecord record = AuditLogRecord.builder()
                .eventType(AuditEventType.DOCUMENT_GENERATION_FAILED)
                .status(AuditLogStatus.ERROR)
                .requestId(currentRequestId())
                .templateId(template != null ? template.getId() : null)
                .templateCode(template != null ? template.getCode() : null)
                .templateName(template != null ? template.getName() : null)
                .templateType(template != null ? template.getType() : null)
                .outputFormat(outputFormat)
                .durationMs(durationMs)
                .storedCopy(storedCopy)
                .errorMessage(truncateErrorMessage(errorMessage))
                .build();
        saveSafely(record);
    }

    private void saveSafely(AuditLogRecord record) {
        try {
            auditLogPersistencePort.save(record);
        } catch (RuntimeException ex) {
            log.warn("Falha ao registrar log de auditoria ({} / template={}): {}",
                    record.getEventType(), record.getTemplateCode(), ex.getMessage());
        }
    }

    private String currentRequestId() {
        String requestId = MDC.get(MDC_REQUEST_ID_KEY);
        return (requestId != null && !requestId.isBlank()) ? requestId : null;
    }

    private String truncateErrorMessage(String message) {
        if (message == null || message.isBlank()) {
            return "Erro inesperado na geração do documento.";
        }
        String singleLine = message.replaceAll("\\s+", " ").trim();
        if (singleLine.length() <= MAX_ERROR_MESSAGE_LENGTH) {
            return singleLine;
        }
        return singleLine.substring(0, MAX_ERROR_MESSAGE_LENGTH - 3) + "...";
    }
}
