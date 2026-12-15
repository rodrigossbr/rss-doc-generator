package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class GeneratedDocumentRecord {

    private final String id;
    private final String templateId;
    private final String code;
    private final String templateName;
    private final TemplateType templateType;
    private final OutputFormat outputFormat;
    private final String fileName;
    private final String contentType;
    private final long size;
    private final String storageFileId;
    private final Map<String, Object> inputData;
    private final Instant createdAt;
}
