package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class DocumentTemplate {

    private final String id;
    private final String code;
    private final String name;
    private final String description;
    private final TemplateType type;
    private final String originalFileName;
    private final String contentType;
    private final long size;
    private final String storageFileId;
    @Builder.Default
    private final List<TemplateVariable> variables = List.of();
    private final Instant createdAt;
    private final Instant updatedAt;
}
