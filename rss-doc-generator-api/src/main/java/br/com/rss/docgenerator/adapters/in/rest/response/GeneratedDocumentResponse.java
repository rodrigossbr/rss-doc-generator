package br.com.rss.docgenerator.adapters.in.rest.response;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import java.util.Map;

public record GeneratedDocumentResponse(
        String id,
        String templateId,
        String code,
        String templateName,
        TemplateType templateType,
        OutputFormat outputFormat,
        String fileName,
        String contentType,
        long size,
        Map<String, Object> inputData,
        Instant createdAt
) {
}
