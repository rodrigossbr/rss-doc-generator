package br.com.rss.docgenerator.adapters.out.mongodb.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.GeneratedDocumentEntity;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GeneratedDocumentEntityMapperTest {

    private final GeneratedDocumentEntityMapper mapper =
            new GeneratedDocumentEntityMapper(new AuditInputDataSanitizer());

    @Test
    void shouldMapToEntityWithSanitizedDataAndBackToDomain() {
        Instant now = Instant.parse("2026-12-16T10:00:00Z");
        GeneratedDocumentRecord record = GeneratedDocumentRecord.builder()
                .id("gen-1")
                .templateId("tpl-1")
                .code("portaria")
                .templateName("Portaria")
                .templateType(TemplateType.DOCX)
                .outputFormat(OutputFormat.PDFA)
                .fileName("portaria.pdf")
                .contentType("application/pdf")
                .size(2048)
                .inputData(Map.of("cliente", "Ana", "logo", "data:image/png;base64,AAAA"))
                .createdAt(now)
                .build();

        GeneratedDocumentEntity entity = mapper.toEntity(record, "grid-1");
        assertThat(entity.getStorageFileId()).isEqualTo("grid-1");
        assertThat((String) entity.getInputData().get("logo")).startsWith("[BASE64_IMAGE_OMITTED");

        GeneratedDocumentRecord domain = mapper.toDomain(entity);
        assertThat(domain.getId()).isEqualTo("gen-1");
        assertThat(domain.getOutputFormat()).isEqualTo(OutputFormat.PDFA);
        assertThat(domain.getStorageFileId()).isEqualTo("grid-1");
    }
}
