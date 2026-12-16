package br.com.rss.docgenerator.adapters.out.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.adapters.out.mongodb.repository.DocumentTemplateRepository;
import br.com.rss.docgenerator.adapters.out.mongodb.repository.GeneratedDocumentRepository;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.GeneratedDocumentNotFoundException;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.data.mongodb.auto-index-creation=true")
@Testcontainers(disabledWithoutDocker = true)
class MongoPersistenceIntegrationTest {

    @Container
    @ServiceConnection
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:8");

    @Autowired
    private MongoTemplatePersistenceAdapter templateAdapter;

    @Autowired
    private MongoGeneratedDocumentPersistenceAdapter generatedDocumentAdapter;

    @Autowired
    private DocumentTemplateRepository templateRepository;

    @Autowired
    private GeneratedDocumentRepository generatedDocumentRepository;

    @BeforeEach
    void cleanDatabase() {
        templateRepository.deleteAll();
        generatedDocumentRepository.deleteAll();
    }

    @Test
    void shouldPersistStreamSearchAndEnforceUniqueCodeOnTemplates() throws Exception {
        byte[] htmlBytes = "<h1>${cliente}</h1>".getBytes(StandardCharsets.UTF_8);

        DocumentTemplate template = DocumentTemplate.builder()
                .code("certidao-municipal")
                .name("Certidão Municipal")
                .type(TemplateType.HTML)
                .originalFileName("certidao.html")
                .contentType(TemplateType.HTML.getMediaType())
                .size(htmlBytes.length)
                .variables(List.of(TemplateVariable.simple("cliente", VariableKind.TEXT)))
                .build();

        DocumentTemplate saved = templateAdapter.save(template, htmlBytes);
        assertThat(saved.getId()).isNotBlank();
        assertThat(saved.getStorageFileId()).isNotBlank();

        try (InputStream stream = templateAdapter.openFileStream(saved.getStorageFileId())) {
            assertThat(stream.readAllBytes()).isEqualTo(htmlBytes);
        }

        Page<DocumentTemplate> found = templateAdapter.findAll(
                TemplateType.HTML, "certidao", PageRequest.of(0, 10));
        assertThat(found.getTotalElements()).isEqualTo(1);

        assertThatThrownBy(() -> templateAdapter.save(template, htmlBytes))
                .isInstanceOf(TemplateAlreadyExistsException.class);
    }

    @Test
    void shouldPersistStreamAndCleanExpiredGeneratedDocumentsAndGridFsBinaries() throws Exception {
        byte[] pdfBytes = "%PDF-1.7-INTEGRATION".getBytes(StandardCharsets.UTF_8);

        GeneratedDocumentRecord record = GeneratedDocumentRecord.builder()
                .templateId("tpl-it-1")
                .code("oficio-it")
                .templateName("Ofício IT")
                .templateType(TemplateType.ODT)
                .outputFormat(OutputFormat.PDFA)
                .fileName("oficio-it.pdf")
                .contentType("application/pdf")
                .size(pdfBytes.length)
                .inputData(Map.of("orgao", "SEFAZ"))
                .build();

        GeneratedDocumentRecord saved = generatedDocumentAdapter.save(record, pdfBytes);
        assertThat(saved.getId()).isNotBlank();

        try (InputStream stream = generatedDocumentAdapter.openFileStream(saved.getStorageFileId())) {
            assertThat(stream.readAllBytes()).isEqualTo(pdfBytes);
        }

        long removed = generatedDocumentAdapter.deleteExpiredBefore(Instant.now().plusSeconds(60), 100);
        assertThat(removed).isEqualTo(1L);
        assertThat(generatedDocumentAdapter.findById(saved.getId())).isEmpty();
        assertThatThrownBy(() -> generatedDocumentAdapter.openFileStream(saved.getStorageFileId()))
                .isInstanceOf(GeneratedDocumentNotFoundException.class);
    }
}
