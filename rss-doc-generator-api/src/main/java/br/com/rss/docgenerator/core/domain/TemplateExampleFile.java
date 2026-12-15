package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;

public record TemplateExampleFile(
        TemplateType type,
        String fileName,
        String mediaType,
        byte[] content
) {
}
