package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateFileDownload;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class GetTemplateUseCaseTest {

    @Mock
    private TemplatePersistenceOutputPort persistencePort;

    private GetTemplateUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetTemplateUseCase(persistencePort);
    }

    @Test
    void shouldFindTemplateByCodeIgnoringCaseAndSpaces() {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato-padrao")
                .name("Contrato Padrão")
                .type(TemplateType.DOCX)
                .build();

        when(persistencePort.findByCode("contrato-padrao")).thenReturn(Optional.of(template));

        DocumentTemplate found = useCase.findByCode("  CONTRATO-PADRAO ");

        assertThat(found.getId()).isEqualTo("tpl-1");
        assertThat(found.getCode()).isEqualTo("contrato-padrao");
    }

    @Test
    void shouldThrowWhenTemplateCodeNotFound() {
        when(persistencePort.findByCode("inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.findByCode("inexistente"))
                .isInstanceOf(TemplateNotFoundException.class)
                .hasMessageContaining("inexistente");
    }

    @Test
    void shouldDownloadOriginalTemplateStreamById() throws Exception {
        byte[] content = "template-bytes".getBytes();
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .originalFileName("contrato.docx")
                .contentType(TemplateType.DOCX.getMediaType())
                .size(content.length)
                .storageFileId("gridfs-1")
                .build();

        when(persistencePort.findById("tpl-1")).thenReturn(Optional.of(template));
        when(persistencePort.openFileStream("gridfs-1")).thenReturn(new ByteArrayInputStream(content));

        TemplateFileDownload download = useCase.downloadById("tpl-1");

        assertThat(download.fileName()).isEqualTo("contrato.docx");
        assertThat(download.size()).isEqualTo(content.length);
        assertThat(download.contentStream().readAllBytes()).isEqualTo(content);
    }

    @Test
    void shouldListTemplatesPaginatedWithTypeAndNormalizedSearch() {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .type(TemplateType.DOCX)
                .build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<DocumentTemplate> expected = new PageImpl<>(List.of(template), pageable, 1);

        when(persistencePort.findAll(TemplateType.DOCX, "contrato", pageable)).thenReturn(expected);

        Page<DocumentTemplate> result = useCase.findAll(TemplateType.DOCX, "  contrato  ", pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(persistencePort).findAll(TemplateType.DOCX, "contrato", pageable);

        when(persistencePort.findAll(null, null, pageable)).thenReturn(expected);
        useCase.findAll(null, "   ", pageable);
        useCase.findAll(null, null, pageable);

        when(persistencePort.findById("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.findById("missing"))
                .isInstanceOf(TemplateNotFoundException.class);

        when(persistencePort.findByCode("")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.findByCode(null))
                .isInstanceOf(TemplateNotFoundException.class);
    }
}
