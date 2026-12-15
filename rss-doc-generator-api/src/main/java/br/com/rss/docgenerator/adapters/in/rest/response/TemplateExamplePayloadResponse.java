package br.com.rss.docgenerator.adapters.in.rest.response;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Schema(description = "Payload JSON de exemplo pronto para ser enviado ao endpoint POST /api/v1/documents/generate.")
public record TemplateExamplePayloadResponse(
        String templateId,
        String code,
        OutputFormat outputFormat,
        String fileName,
        boolean storeCopy,
        Map<String, Object> data
) {
}
