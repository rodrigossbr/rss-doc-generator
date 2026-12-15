package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.GeneratedDocument;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.IncompatibleOutputFormatException;
import br.com.rss.docgenerator.core.ports.in.GenerateDocumentInputPort.GenerateDocumentCommand;
import br.com.rss.docgenerator.core.ports.out.ExcelTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
import br.com.rss.docgenerator.core.ports.out.PdfConverterOutputPort;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import br.com.rss.docgenerator.core.ports.out.TextTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.WordTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.validator.GenerateDocumentCommandValidator;
import br.com.rss.docgenerator.core.validator.OutputFormatValidator;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GenerateDocumentUseCaseTest {

    @Mock
    private TemplatePersistenceOutputPort persistencePort;

    @Mock
    private GeneratedDocumentPersistenceOutputPort generatedDocumentPersistencePort;

    @Mock
    private WordTemplateEngineOutputPort wordEnginePort;

    @Mock
    private ExcelTemplateEngineOutputPort excelEnginePort;

    @Mock
    private TextTemplateEngineOutputPort textEnginePort;

    @Mock
    private PdfConverterOutputPort pdfConverterPort;

    private GenerateDocumentUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GenerateDocumentUseCase(
                persistencePort,
                generatedDocumentPersistencePort,
                wordEnginePort,
                excelEnginePort,
                textEnginePort,
                pdfConverterPort,
                new GenerateDocumentCommandValidator(),
                new OutputFormatValidator());
    }

    @Test
    void shouldGeneratePdfFromDocxTemplateWithoutStoringCopy() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .name("Contrato")
                .type(TemplateType.DOCX)
                .storageFileId("file-1")
                .build();

        byte[] rawTemplate = "docx-template".getBytes();
        byte[] renderedDocx = "rendered-docx".getBytes();
        byte[] renderedPdf = "%PDF-1.4".getBytes();
        Map<String, Object> data = Map.of("cliente", "Rodrigo");

        when(persistencePort.findByCode("contrato")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-1")).thenReturn(rawTemplate);
        when(wordEnginePort.render(rawTemplate, data)).thenReturn(renderedDocx);
        when(pdfConverterPort.convertDocxToPdf(renderedDocx, "contrato-final.docx")).thenReturn(renderedPdf);

        GeneratedDocument result = useCase.execute(new GenerateDocumentCommand(
                null, "contrato", OutputFormat.PDF, "contrato-final", data, false));

        assertThat(result.storedDocumentId()).isNull();
        assertThat(result.format()).isEqualTo(OutputFormat.PDF);
        assertThat(result.fileName()).isEqualTo("contrato-final.pdf");
        assertThat(result.contentType()).isEqualTo("application/pdf");
        assertThat(result.size()).isEqualTo(renderedPdf.length);
        assertThat(result.contentStream().readAllBytes()).isEqualTo(renderedPdf);
        verifyNoInteractions(excelEnginePort, generatedDocumentPersistencePort);
    }

    @Test
    void shouldStoreCopyWhenStoreCopyFlagIsTrue() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .name("Contrato Padrão")
                .type(TemplateType.DOCX)
                .storageFileId("file-1")
                .build();

        byte[] rawTemplate = "docx-template".getBytes();
        byte[] renderedDocx = "rendered-docx".getBytes();
        byte[] renderedPdf = "%PDF-1.4-copy".getBytes();
        Map<String, Object> data = Map.of("cliente", "Rodrigo");

        when(persistencePort.findByCode("contrato")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-1")).thenReturn(rawTemplate);
        when(wordEnginePort.render(rawTemplate, data)).thenReturn(renderedDocx);
        when(pdfConverterPort.convertDocxToPdf(renderedDocx, "contrato-salvo.docx")).thenReturn(renderedPdf);
        when(generatedDocumentPersistencePort.save(any(GeneratedDocumentRecord.class), eq(renderedPdf)))
                .thenAnswer(invocation -> {
                    GeneratedDocumentRecord rec = invocation.getArgument(0);
                    return rec.toBuilder().id("gen-doc-99").storageFileId("gridfs-99").build();
                });

        GeneratedDocument result = useCase.execute(new GenerateDocumentCommand(
                null, "contrato", OutputFormat.PDF, "contrato-salvo", data, true));

        assertThat(result.storedDocumentId()).isEqualTo("gen-doc-99");
        assertThat(result.fileName()).isEqualTo("contrato-salvo.pdf");
        assertThat(result.size()).isEqualTo(renderedPdf.length);
        assertThat(result.contentStream().readAllBytes()).isEqualTo(renderedPdf);

        ArgumentCaptor<GeneratedDocumentRecord> captor = ArgumentCaptor.forClass(GeneratedDocumentRecord.class);
        verify(generatedDocumentPersistencePort).save(captor.capture(), eq(renderedPdf));
        GeneratedDocumentRecord savedRecord = captor.getValue();
        assertThat(savedRecord.getTemplateId()).isEqualTo("tpl-1");
        assertThat(savedRecord.getCode()).isEqualTo("contrato");
        assertThat(savedRecord.getOutputFormat()).isEqualTo(OutputFormat.PDF);
        assertThat(savedRecord.getSize()).isEqualTo(renderedPdf.length);
        assertThat(savedRecord.getInputData()).isEqualTo(data);
    }

    @Test
    void shouldGenerateXlsxFromExcelTemplate() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-2")
                .code("planilha-vendas")
                .type(TemplateType.XLSX)
                .storageFileId("file-2")
                .build();

        byte[] rawTemplate = "xlsx-template".getBytes();
        byte[] renderedXlsx = "rendered-xlsx".getBytes();

        when(persistencePort.findById("tpl-2")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-2")).thenReturn(rawTemplate);
        when(excelEnginePort.render(eq(rawTemplate), any())).thenReturn(renderedXlsx);

        GeneratedDocument result = useCase.execute(new GenerateDocumentCommand(
                "tpl-2", null, null, null, Map.of("mes", "Dezembro"), false));

        assertThat(result.storedDocumentId()).isNull();
        assertThat(result.format()).isEqualTo(OutputFormat.XLSX);
        assertThat(result.fileName()).isEqualTo("planilha-vendas.xlsx");
        assertThat(result.size()).isEqualTo(renderedXlsx.length);
        assertThat(result.contentStream().readAllBytes()).isEqualTo(renderedXlsx);
        verify(excelEnginePort).render(eq(rawTemplate), any());
        verifyNoInteractions(wordEnginePort, textEnginePort, pdfConverterPort, generatedDocumentPersistencePort);
    }

    @Test
    void shouldGenerateHtmlFromHtmlTemplate() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-3")
                .code("email-welcome")
                .type(TemplateType.HTML)
                .storageFileId("file-3")
                .build();

        byte[] rawTemplate = "<h1>${cliente}</h1>".getBytes();
        byte[] renderedHtml = "<h1>Rodrigo</h1>".getBytes();

        when(persistencePort.findByCode("email-welcome")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-3")).thenReturn(rawTemplate);
        when(textEnginePort.render(eq(TemplateType.HTML), eq(rawTemplate), any())).thenReturn(renderedHtml);

        GeneratedDocument result = useCase.execute(new GenerateDocumentCommand(
                null, "email-welcome", null, "boas-vindas", Map.of("cliente", "Rodrigo"), false));

        assertThat(result.format()).isEqualTo(OutputFormat.HTML);
        assertThat(result.fileName()).isEqualTo("boas-vindas.html");
        assertThat(result.contentType()).isEqualTo("text/html; charset=UTF-8");
        assertThat(result.size()).isEqualTo(renderedHtml.length);
        assertThat(result.contentStream().readAllBytes()).isEqualTo(renderedHtml);
        verifyNoInteractions(wordEnginePort, excelEnginePort, pdfConverterPort);
    }

    @Test
    void shouldRejectPdfGenerationFromExcelTemplate() {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-2")
                .code("planilha-vendas")
                .type(TemplateType.XLSX)
                .storageFileId("file-2")
                .build();

        when(persistencePort.findById("tpl-2")).thenReturn(Optional.of(template));

        assertThatThrownBy(() -> useCase.execute(new GenerateDocumentCommand(
                "tpl-2", null, OutputFormat.PDF, "saida", Map.of(), true)))
                .isInstanceOf(IncompatibleOutputFormatException.class)
                .hasMessageContaining("Word (.docx)");

        verifyNoInteractions(wordEnginePort, excelEnginePort, pdfConverterPort, generatedDocumentPersistencePort);
    }
}
