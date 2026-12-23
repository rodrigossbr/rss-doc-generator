package br.com.rss.docgenerator.adapters.in.rest.mappers;

import br.com.rss.docgenerator.adapters.in.rest.request.GenerateDocumentRequest;
import br.com.rss.docgenerator.adapters.in.rest.response.GeneratedDocumentResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.RetentionPolicyResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.SupportedDocumentTypeResponse;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.domain.RetentionPolicy;
import br.com.rss.docgenerator.core.domain.SupportedDocumentType;
import br.com.rss.docgenerator.core.ports.in.GenerateDocumentInputPort.GenerateDocumentCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Component;

@Component
public class GeneratedDocumentRestMapper {

    public GenerateDocumentCommand toCommand(GenerateDocumentRequest request) {
        return new GenerateDocumentCommand(
                request.templateId(),
                request.code(),
                request.outputFormat(),
                request.fileName(),
                request.data(),
                Boolean.TRUE.equals(request.storeCopy()),
                Boolean.TRUE.equals(request.pdfUa()),
                request.charset(),
                request.lineEnding()
        );
    }

    public GeneratedDocumentResponse toResponse(GeneratedDocumentRecord domain) {
        return new GeneratedDocumentResponse(
                domain.getId(),
                domain.getTemplateId(),
                domain.getCode(),
                domain.getTemplateName(),
                domain.getTemplateType(),
                domain.getOutputFormat(),
                domain.getFileName(),
                domain.getContentType(),
                domain.getSize(),
                domain.getInputData(),
                domain.getCreatedAt()
        );
    }

    public PagedModel<GeneratedDocumentResponse> toPagedModel(Page<GeneratedDocumentRecord> page) {
        return new PagedModel<>(page.map(this::toResponse));
    }

    public SupportedDocumentTypeResponse toSupportedTypeResponse(SupportedDocumentType domain) {
        return new SupportedDocumentTypeResponse(
                domain.type(),
                domain.extension(),
                domain.mediaType(),
                domain.defaultOutputFormat(),
                domain.supportedOutputFormats()
        );
    }

    public RetentionPolicyResponse toRetentionPolicyResponse(RetentionPolicy domain) {
        return new RetentionPolicyResponse(
                domain.generatedDocumentsDays(),
                domain.isGeneratedDocumentsAutoCleanupEnabled(),
                domain.auditLogsDays(),
                domain.isAuditLogsAutoCleanupEnabled(),
                domain.cleanupCron(),
                domain.batchSize()
        );
    }
}
