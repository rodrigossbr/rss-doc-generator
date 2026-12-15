package br.com.rss.docgenerator.adapters.in.rest.response;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import java.util.List;

public record TemplateResponse(
        String id,
        String code,
        String name,
        String description,
        TemplateType type,
        String originalFileName,
        String contentType,
        long size,
        List<TemplateVariableResponse> variables,
        Instant createdAt,
        Instant updatedAt
) {
}
