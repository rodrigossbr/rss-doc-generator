package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.util.List;

public record SupportedDocumentType(
        TemplateType type,
        String extension,
        String mediaType,
        OutputFormat defaultOutputFormat,
        List<OutputFormat> supportedOutputFormats
) {
}
