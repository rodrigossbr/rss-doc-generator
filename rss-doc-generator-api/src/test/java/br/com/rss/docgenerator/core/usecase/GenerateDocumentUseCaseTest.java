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
import br.com.rss.docgenerator.core.domain.PdfConversionOptions;
import br.com.rss.docgenerator.core.domain.enums.LineEnding;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.TextEncoding;
import br.com.rss.docgenerator.core.exception.IncompatibleOutputFormatException;
import br.com.rss.docgenerator.core.ports.in.GenerateDocumentInputPort.GenerateDocumentCommand;
import br.com.rss.docgenerator.core.ports.out.ExcelTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
import br.com.rss.docgenerator.core.ports.out.OpenDocumentTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.PdfConverterOutputPort;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import br.com.rss.docgenerator.core.ports.out.TextTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.WordTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.validator.GenerateDocumentCommandValidator;
import br.com.rss.docgenerator.core.validator.OutputFormatValidator;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.nio.charset.StandardCharsets;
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
    private OpenDocumentTemplateEngineOutputPort openDocumentEnginePort;

    @Mock
    private TextTemplateEngineOutputPort textEnginePort;

    @Mock
    private PdfConverterOutputPort pdfConverterPort;

    @Mock
    private AuditLogRecorder auditLogRecorder;

    private SimpleMeterRegistry meterRegistry;
    private GenerateDocumentUseCase useCase;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        useCase = new GenerateDocumentUseCase(
                persistencePort,
                generatedDocumentPersistencePort,
                wordEnginePort,
                excelEnginePort,
                openDocumentEnginePort,
                textEnginePort,
                pdfConverterPort,
                new GenerateDocumentCommandValidator(),
                new OutputFormatValidator(),
                meterRegistry,
                auditLogRecorder);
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
        when(pdfConverterPort.convertOfficeToPdf(
                renderedDocx, "contrato-final.docx", PdfConversionOptions.standard()))
                .thenReturn(renderedPdf);

        GeneratedDocument result = useCase.execute(new GenerateDocumentCommand(
                null, "contrato", OutputFormat.PDF, "contrato-final", data, false));

        assertThat(result.storedDocumentId()).isNull();
        assertThat(result.format()).isEqualTo(OutputFormat.PDF);
        assertThat(result.fileName()).isEqualTo("contrato-final.pdf");
        assertThat(result.contentType()).isEqualTo("application/pdf");
        assertThat(result.size()).isEqualTo(renderedPdf.length);
        assertThat(result.contentStream().readAllBytes()).isEqualTo(renderedPdf);
        verifyNoInteractions(excelEnginePort, openDocumentEnginePort, generatedDocumentPersistencePort);
        verify(auditLogRecorder).recordDocumentGenerated(
                eq(template),
                eq(OutputFormat.PDF),
                eq("contrato-final.pdf"),
                eq((long) renderedPdf.length),
                any(Long.class),
                eq(false),
                eq(null));
    }

    @Test
    void shouldGeneratePdfAWithPdfUaFromDocxTemplate() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("portaria")
                .type(TemplateType.DOCX)
                .storageFileId("file-1")
                .build();

        byte[] rawTemplate = "docx-template".getBytes();
        byte[] renderedDocx = "rendered-docx".getBytes();
        byte[] renderedPdfA = "%PDF-1.7-PDFA".getBytes();
        Map<String, Object> data = Map.of("numero", "001/2026");

        when(persistencePort.findByCode("portaria")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-1")).thenReturn(rawTemplate);
        when(wordEnginePort.render(rawTemplate, data)).thenReturn(renderedDocx);
        when(pdfConverterPort.convertOfficeToPdf(
                renderedDocx, "portaria-001.docx", new PdfConversionOptions(true, true)))
                .thenReturn(renderedPdfA);

        GeneratedDocument result = useCase.execute(new GenerateDocumentCommand(
                null, "portaria", OutputFormat.PDFA, "portaria-001", data, false, true, null, null));

        assertThat(result.format()).isEqualTo(OutputFormat.PDFA);
        assertThat(result.fileName()).isEqualTo("portaria-001.pdf");
        assertThat(result.contentType()).isEqualTo("application/pdf");
        assertThat(result.contentStream().readAllBytes()).isEqualTo(renderedPdfA);
        assertThat(meterRegistry.find("doc.generation.duration")
                .tag("outputFormat", "PDFA")
                .tag("outcome", "success")
                .timer()).isNotNull();
        assertThat(meterRegistry.find("doc.generation.bytes")
                .tag("outputFormat", "PDFA")
                .summary()).isNotNull();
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
        when(pdfConverterPort.convertOfficeToPdf(
                renderedDocx, "contrato-salvo.docx", PdfConversionOptions.standard()))
                .thenReturn(renderedPdf);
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
        verify(auditLogRecorder).recordDocumentGenerated(
                eq(template),
                eq(OutputFormat.PDF),
                eq("contrato-salvo.pdf"),
                eq((long) renderedPdf.length),
                any(Long.class),
                eq(true),
                eq("gen-doc-99"));
    }

    @Test
    void shouldRecordFailureAuditLogWhenRenderingFails() {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-err")
                .code("contrato-erro")
                .name("Contrato Erro")
                .type(TemplateType.DOCX)
                .storageFileId("file-err")
                .build();

        when(persistencePort.findByCode("contrato-erro")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-err")).thenReturn("raw".getBytes());
        when(wordEnginePort.render(any(), any())).thenThrow(new RuntimeException("Erro no motor"));

        assertThatThrownBy(() -> useCase.execute(new GenerateDocumentCommand(
                null, "contrato-erro", OutputFormat.DOCX, "saida", Map.of(), false)))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Erro no motor");

        verify(auditLogRecorder).recordDocumentGenerationFailed(
                eq(template),
                eq(OutputFormat.DOCX),
                any(Long.class),
                eq(false),
                eq("Erro no motor"));
    }

    @Test
    void shouldGenerateXlsxAndPdfFromExcelTemplate() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-2")
                .code("planilha-vendas")
                .type(TemplateType.XLSX)
                .storageFileId("file-2")
                .build();

        byte[] rawTemplate = "xlsx-template".getBytes();
        byte[] renderedXlsx = "rendered-xlsx".getBytes();
        byte[] renderedPdf = "%PDF-XLSX".getBytes();

        when(persistencePort.findById("tpl-2")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-2")).thenReturn(rawTemplate);
        when(excelEnginePort.render(eq(rawTemplate), any())).thenReturn(renderedXlsx);
        when(pdfConverterPort.convertOfficeToPdf(
                renderedXlsx, "planilha-vendas.xlsx", PdfConversionOptions.standard()))
                .thenReturn(renderedPdf);

        GeneratedDocument xlsxResult = useCase.execute(new GenerateDocumentCommand(
                "tpl-2", null, null, null, Map.of("mes", "Dezembro"), false));
        assertThat(xlsxResult.format()).isEqualTo(OutputFormat.XLSX);
        assertThat(xlsxResult.fileName()).isEqualTo("planilha-vendas.xlsx");
        assertThat(xlsxResult.contentStream().readAllBytes()).isEqualTo(renderedXlsx);

        GeneratedDocument pdfResult = useCase.execute(new GenerateDocumentCommand(
                "tpl-2", null, OutputFormat.PDF, null, Map.of("mes", "Dezembro"), false));
        assertThat(pdfResult.format()).isEqualTo(OutputFormat.PDF);
        assertThat(pdfResult.fileName()).isEqualTo("planilha-vendas.pdf");
        assertThat(pdfResult.contentStream().readAllBytes()).isEqualTo(renderedPdf);
    }

    @Test
    void shouldGenerateOdtAndPdfAFromOpenDocumentTemplate() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-odt")
                .code("oficio-odt")
                .type(TemplateType.ODT)
                .storageFileId("file-odt")
                .build();

        byte[] rawTemplate = "odt-template".getBytes();
        byte[] renderedOdt = "rendered-odt".getBytes();
        byte[] renderedPdfA = "%PDF-ODT-A".getBytes();

        when(persistencePort.findByCode("oficio-odt")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-odt")).thenReturn(rawTemplate);
        when(openDocumentEnginePort.render(eq(TemplateType.ODT), eq(rawTemplate), any()))
                .thenReturn(renderedOdt);
        when(pdfConverterPort.convertOfficeToPdf(
                renderedOdt, "oficio-odt.odt", new PdfConversionOptions(true, false)))
                .thenReturn(renderedPdfA);

        GeneratedDocument odtResult = useCase.execute(new GenerateDocumentCommand(
                null, "oficio-odt", OutputFormat.ODT, null, Map.of("orgao", "SEFAZ"), false));
        assertThat(odtResult.format()).isEqualTo(OutputFormat.ODT);
        assertThat(odtResult.fileName()).isEqualTo("oficio-odt.odt");
        assertThat(odtResult.contentStream().readAllBytes()).isEqualTo(renderedOdt);

        GeneratedDocument pdfaResult = useCase.execute(new GenerateDocumentCommand(
                null, "oficio-odt", OutputFormat.PDFA, null, Map.of("orgao", "SEFAZ"), false));
        assertThat(pdfaResult.format()).isEqualTo(OutputFormat.PDFA);
        assertThat(pdfaResult.fileName()).isEqualTo("oficio-odt.pdf");
        assertThat(pdfaResult.contentStream().readAllBytes()).isEqualTo(renderedPdfA);
    }

    @Test
    void shouldGenerateHtmlAndPdfAFromHtmlTemplateViaChromium() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-3")
                .code("certidao-html")
                .type(TemplateType.HTML)
                .storageFileId("file-3")
                .build();

        byte[] rawTemplate = "<h1>${cliente}</h1>".getBytes(StandardCharsets.UTF_8);
        byte[] renderedHtml = "<h1>Rodrigo</h1>".getBytes(StandardCharsets.UTF_8);
        byte[] renderedPdfA = "%PDF-CHROMIUM".getBytes(StandardCharsets.UTF_8);

        when(persistencePort.findByCode("certidao-html")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-3")).thenReturn(rawTemplate);
        when(textEnginePort.render(eq(TemplateType.HTML), eq(rawTemplate), any())).thenReturn(renderedHtml);
        when(pdfConverterPort.convertHtmlToPdf(renderedHtml, new PdfConversionOptions(true, true)))
                .thenReturn(renderedPdfA);

        GeneratedDocument htmlResult = useCase.execute(new GenerateDocumentCommand(
                null, "certidao-html", null, "certidao", Map.of("cliente", "Rodrigo"), false));
        assertThat(htmlResult.format()).isEqualTo(OutputFormat.HTML);
        assertThat(htmlResult.fileName()).isEqualTo("certidao.html");
        assertThat(htmlResult.contentType()).isEqualTo("text/html; charset=UTF-8");
        assertThat(htmlResult.contentStream().readAllBytes()).isEqualTo(renderedHtml);

        GeneratedDocument pdfaResult = useCase.execute(new GenerateDocumentCommand(
                null, "certidao-html", OutputFormat.PDFA, "certidao", Map.of("cliente", "Rodrigo"),
                false, true, null, null));
        assertThat(pdfaResult.format()).isEqualTo(OutputFormat.PDFA);
        assertThat(pdfaResult.fileName()).isEqualTo("certidao.pdf");
        assertThat(pdfaResult.contentStream().readAllBytes()).isEqualTo(renderedPdfA);
    }

    @Test
    void shouldApplyUtf8BomAndCrlfToCsvOutput() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-csv")
                .code("export-csv")
                .type(TemplateType.CSV)
                .storageFileId("file-csv")
                .build();

        byte[] rawTemplate = "a;b\n${x};${y}".getBytes(StandardCharsets.UTF_8);
        byte[] renderedUtf8 = "a;b\n1;2\n".getBytes(StandardCharsets.UTF_8);

        when(persistencePort.findByCode("export-csv")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-csv")).thenReturn(rawTemplate);
        when(textEnginePort.render(eq(TemplateType.CSV), eq(rawTemplate), any())).thenReturn(renderedUtf8);

        GeneratedDocument result = useCase.execute(new GenerateDocumentCommand(
                null, "export-csv", OutputFormat.CSV, "dados", Map.of("x", "1", "y", "2"),
                false, false, TextEncoding.UTF_8_BOM, LineEnding.CRLF));

        byte[] content = result.contentStream().readAllBytes();
        assertThat(content[0]).isEqualTo((byte) 0xEF);
        assertThat(content[1]).isEqualTo((byte) 0xBB);
        assertThat(content[2]).isEqualTo((byte) 0xBF);
        assertThat(new String(content, 3, content.length - 3, StandardCharsets.UTF_8))
                .isEqualTo("a;b\r\n1;2\r\n");
        assertThat(result.contentType()).isEqualTo("text/csv; charset=UTF-8");
    }

    @Test
    void shouldApplyIso88591EncodingToTxtOutput() throws Exception {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-txt")
                .code("remessa-cnab")
                .type(TemplateType.TXT)
                .storageFileId("file-txt")
                .build();

        byte[] rawTemplate = "Órgão ${nome}".getBytes(StandardCharsets.UTF_8);
        byte[] renderedUtf8 = "Órgão Fazenda".getBytes(StandardCharsets.UTF_8);

        when(persistencePort.findByCode("remessa-cnab")).thenReturn(Optional.of(template));
        when(persistencePort.loadFileContent("file-txt")).thenReturn(rawTemplate);
        when(textEnginePort.render(eq(TemplateType.TXT), eq(rawTemplate), any())).thenReturn(renderedUtf8);

        GeneratedDocument result = useCase.execute(new GenerateDocumentCommand(
                null, "remessa-cnab", OutputFormat.TXT, "remessa", Map.of("nome", "Fazenda"),
                false, false, TextEncoding.ISO_8859_1, LineEnding.CRLF));

        assertThat(result.contentType()).isEqualTo("text/plain; charset=ISO-8859-1");
        assertThat(result.contentStream().readAllBytes())
                .isEqualTo("Órgão Fazenda".getBytes(StandardCharsets.ISO_8859_1));
    }

    @Test
    void shouldRejectPdfGenerationFromCsvTemplate() {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-csv")
                .code("export-csv")
                .type(TemplateType.CSV)
                .storageFileId("file-csv")
                .build();

        when(persistencePort.findById("tpl-csv")).thenReturn(Optional.of(template));

        assertThatThrownBy(() -> useCase.execute(new GenerateDocumentCommand(
                "tpl-csv", null, OutputFormat.PDF, "saida", Map.of(), true)))
                .isInstanceOf(IncompatibleOutputFormatException.class)
                .hasMessageContaining("CSV");

        verifyNoInteractions(
                wordEnginePort,
                excelEnginePort,
                openDocumentEnginePort,
                pdfConverterPort,
                generatedDocumentPersistencePort);
    }

    @Test
    void shouldCoverNativeDocxOdsBranchesNullDataSanitizedFilenameAndNotFoundErrors() throws Exception {
        // Constructor without MeterRegistry
        GenerateDocumentUseCase defaultMetricsUseCase = new GenerateDocumentUseCase(
                persistencePort,
                generatedDocumentPersistencePort,
                wordEnginePort,
                excelEnginePort,
                openDocumentEnginePort,
                textEnginePort,
                pdfConverterPort,
                new GenerateDocumentCommandValidator(),
                new OutputFormatValidator());

        DocumentTemplate docxTpl = DocumentTemplate.builder()
                .id("tpl-d")
                .code("doc")
                .type(TemplateType.DOCX)
                .storageFileId("f-d")
                .build();
        when(persistencePort.findById("tpl-d")).thenReturn(Optional.of(docxTpl));
        when(persistencePort.loadFileContent("f-d")).thenReturn("raw".getBytes());
        when(wordEnginePort.render(any(), any())).thenReturn("docx-out".getBytes());

        GeneratedDocument nativeDocx = defaultMetricsUseCase.execute(new GenerateDocumentCommand(
                "tpl-d", null, OutputFormat.DOCX, "   ", null, false));
        assertThat(nativeDocx.fileName()).isEqualTo("doc.docx");

        // ODS native + ODS -> PDF
        DocumentTemplate odsTpl = DocumentTemplate.builder()
                .id("tpl-ods")
                .code("planilha-ods")
                .type(TemplateType.ODS)
                .storageFileId("f-ods")
                .build();
        when(persistencePort.findByCode("planilha-ods")).thenReturn(Optional.of(odsTpl));
        when(persistencePort.loadFileContent("f-ods")).thenReturn("raw-ods".getBytes());
        when(openDocumentEnginePort.render(eq(TemplateType.ODS), any(), any())).thenReturn("ods-out".getBytes());
        when(pdfConverterPort.convertOfficeToPdf(any(), eq("documento.ods"), any())).thenReturn("%PDF".getBytes());

        GeneratedDocument nativeOds = useCase.execute(new GenerateDocumentCommand(
                null, "planilha-ods", OutputFormat.ODS, "!!!", null, false));
        assertThat(nativeOds.fileName()).isEqualTo("_.ods");

        GeneratedDocument odsPdf = useCase.execute(new GenerateDocumentCommand(
                null, "planilha-ods", OutputFormat.PDF, ".ods", null, false));
        assertThat(odsPdf.fileName()).isEqualTo("documento.pdf");

        // Template not found by ID and by Code
        when(persistencePort.findById("missing-id")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute(new GenerateDocumentCommand(
                "missing-id", null, null, null, Map.of(), false)))
                .isInstanceOf(br.com.rss.docgenerator.core.exception.TemplateNotFoundException.class);

        when(persistencePort.findByCode("missing-code")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute(new GenerateDocumentCommand(
                null, "missing-code", null, null, Map.of(), false)))
                .isInstanceOf(br.com.rss.docgenerator.core.exception.TemplateNotFoundException.class);
    }
}
