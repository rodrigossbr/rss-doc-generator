package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import java.util.Map;

public record TemplateExamplePayload(
        String templateId,
        String code,
        OutputFormat outputFormat,
        String fileName,
        boolean storeCopy,
        Map<String, Object> data
) {
}
