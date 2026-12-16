package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.GeneratedDocument;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.GeneratedDocumentNotFoundException;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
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
class GetGeneratedDocumentUseCaseTest {

    @Mock
    private GeneratedDocumentPersistenceOutputPort persistencePort;

    private GetGeneratedDocumentUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetGeneratedDocumentUseCase(persistencePort);
    }

    @Test
    void shouldDownloadStoredDocumentByIdAsStream() throws Exception {
        byte[] pdfBytes = "%PDF-1.4".getBytes();
        GeneratedDocumentRecord record = GeneratedDocumentRecord.builder()
                .id("gen-1")
                .templateId("tpl-1")
                .code("contrato")
                .templateType(TemplateType.DOCX)
                .outputFormat(OutputFormat.PDF)
                .fileName("contrato-joao.pdf")
                .contentType("application/pdf")
                .size(pdfBytes.length)
                .storageFileId("gridfs-1")
                .build();

        when(persistencePort.findById("gen-1")).thenReturn(Optional.of(record));
        when(persistencePort.openFileStream("gridfs-1")).thenReturn(new ByteArrayInputStream(pdfBytes));

        GeneratedDocument downloaded = useCase.downloadById("gen-1");

        assertThat(downloaded.storedDocumentId()).isEqualTo("gen-1");
        assertThat(downloaded.fileName()).isEqualTo("contrato-joao.pdf");
        assertThat(downloaded.size()).isEqualTo(pdfBytes.length);
        assertThat(downloaded.contentStream().readAllBytes()).isEqualTo(pdfBytes);
    }

    @Test
    void shouldFilterStoredDocumentsByCodeWithPagination() {
        GeneratedDocumentRecord record = GeneratedDocumentRecord.builder()
                .id("gen-1")
                .code("contrato")
                .build();
        Pageable pageable = PageRequest.of(0, 20);
        Page<GeneratedDocumentRecord> page = new PageImpl<>(List.of(record), pageable, 1);
        when(persistencePort.findByCode("contrato", pageable)).thenReturn(page);

        Page<GeneratedDocumentRecord> results = useCase.findAll(null, " CONTRATO ", pageable);

        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getTotalElements()).isEqualTo(1);
        verify(persistencePort).findByCode("contrato", pageable);

        when(persistencePort.findByTemplateId("tpl-1", pageable)).thenReturn(page);
        useCase.findAll(" tpl-1 ", null, pageable);
        verify(persistencePort).findByTemplateId("tpl-1", pageable);

        when(persistencePort.findAll(pageable)).thenReturn(page);
        useCase.findAll("   ", "   ", pageable);
        useCase.findAll(null, null, pageable);
    }

    @Test
    void shouldThrowWhenStoredDocumentNotFound() {
        when(persistencePort.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.findById("missing"))
                .isInstanceOf(GeneratedDocumentNotFoundException.class)
                .hasMessageContaining("missing");
    }
}
