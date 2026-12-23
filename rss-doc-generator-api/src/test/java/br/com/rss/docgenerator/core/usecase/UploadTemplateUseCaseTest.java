package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import br.com.rss.docgenerator.core.ports.in.UploadTemplateInputPort.UploadTemplateCommand;
import br.com.rss.docgenerator.core.ports.out.ExcelTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.OpenDocumentTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import br.com.rss.docgenerator.core.ports.out.TextTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.WordTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.validator.TemplateFileValidator;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UploadTemplateUseCaseTest {

    private static final byte[] VALID_ZIP_BYTES = new byte[]{0x50, 0x4B, 0x03, 0x04, 0x14, 0x00};

    @Mock
    private TemplatePersistenceOutputPort persistencePort;

    @Mock
    private WordTemplateEngineOutputPort wordEnginePort;

    @Mock
    private ExcelTemplateEngineOutputPort excelEnginePort;

    @Mock
    private OpenDocumentTemplateEngineOutputPort openDocumentEnginePort;

    @Mock
    private TextTemplateEngineOutputPort textEnginePort;

    @Mock
    private AuditLogRecorder auditLogRecorder;

    private UploadTemplateUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new UploadTemplateUseCase(
                persistencePort,
                wordEnginePort,
                excelEnginePort,
                openDocumentEnginePort,
                textEnginePort,
                new TemplateFileValidator(),
                auditLogRecorder);
    }

    @Test
    void shouldUploadValidDocxTemplateAndPersistExtractedVariables() {
        List<TemplateVariable> extracted = List.of(
                TemplateVariable.simple("cliente", VariableKind.TEXT),
                TemplateVariable.simple("logo", VariableKind.IMAGE)
        );
        when(persistencePort.existsByCode("contrato-padrao")).thenReturn(false);
        when(wordEnginePort.extractVariables(VALID_ZIP_BYTES)).thenReturn(extracted);
        when(persistencePort.save(any(DocumentTemplate.class), eq(VALID_ZIP_BYTES)))
                .thenAnswer(invocation -> {
                    DocumentTemplate tpl = invocation.getArgument(0);
                    return tpl.toBuilder().id("generated-id").build();
                });

        DocumentTemplate saved = useCase.execute(new UploadTemplateCommand(
                null,
                "Contrato Padrao",
                "Modelo oficial",
                "contrato.docx",
                null,
                VALID_ZIP_BYTES));

        assertThat(saved.getId()).isEqualTo("generated-id");
        assertThat(saved.getCode()).isEqualTo("contrato-padrao");
        assertThat(saved.getType()).isEqualTo(TemplateType.DOCX);
        assertThat(saved.getVariables()).isEqualTo(extracted);
        verify(wordEnginePort).extractVariables(VALID_ZIP_BYTES);
        verify(auditLogRecorder).recordTemplateEvent(AuditEventType.TEMPLATE_CREATED, saved);
    }

    @Test
    void shouldUploadHtmlTemplateAndExtractVariablesViaTextEngine() {
        byte[] htmlBytes = "<h1>Olá ${cliente}</h1>".getBytes(StandardCharsets.UTF_8);
        List<TemplateVariable> extracted = List.of(TemplateVariable.simple("cliente", VariableKind.TEXT));

        when(persistencePort.existsByCode("email-boas-vindas")).thenReturn(false);
        when(textEnginePort.extractVariables(TemplateType.HTML, htmlBytes)).thenReturn(extracted);
        when(persistencePort.save(any(DocumentTemplate.class), eq(htmlBytes)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DocumentTemplate saved = useCase.execute(new UploadTemplateCommand(
                "email-boas-vindas",
                "Email Boas-Vindas",
                null,
                "boas-vindas.html",
                "text/html",
                htmlBytes));

        assertThat(saved.getType()).isEqualTo(TemplateType.HTML);
        assertThat(saved.getVariables()).isEqualTo(extracted);
        verify(textEnginePort).extractVariables(TemplateType.HTML, htmlBytes);
    }

    @Test
    void shouldUploadOdtTemplateAndExtractVariablesViaOpenDocumentEngine() {
        List<TemplateVariable> extracted = List.of(TemplateVariable.simple("orgao", VariableKind.TEXT));

        when(persistencePort.existsByCode("oficio-odt")).thenReturn(false);
        when(openDocumentEnginePort.extractVariables(TemplateType.ODT, VALID_ZIP_BYTES)).thenReturn(extracted);
        when(persistencePort.save(any(DocumentTemplate.class), eq(VALID_ZIP_BYTES)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DocumentTemplate saved = useCase.execute(new UploadTemplateCommand(
                "oficio-odt",
                "Ofício ODT",
                null,
                "oficio.odt",
                null,
                VALID_ZIP_BYTES));

        assertThat(saved.getType()).isEqualTo(TemplateType.ODT);
        assertThat(saved.getVariables()).isEqualTo(extracted);
        verify(openDocumentEnginePort).extractVariables(TemplateType.ODT, VALID_ZIP_BYTES);
    }

    @Test
    void shouldRejectUnsupportedExtension() {
        assertThatThrownBy(() -> useCase.execute(new UploadTemplateCommand(
                "doc-pdf", "Template PDF", null, "modelo.pdf", "application/pdf", VALID_ZIP_BYTES)))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining(".docx")
                .hasMessageContaining(".odt")
                .hasMessageContaining(".xml");
    }

    @Test
    void shouldRejectCorruptedNonZipFile() {
        assertThatThrownBy(() -> useCase.execute(new UploadTemplateCommand(
                "doc-fake", "Fake Docx", null, "fake.docx", null, "plain text".getBytes())))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("DOCX (.docx)");
    }

    @Test
    void shouldRejectDuplicateTemplateCode() {
        when(persistencePort.existsByCode("planilha-mensal")).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute(new UploadTemplateCommand(
                "planilha-mensal", "Planilha Mensal", null, "planilha.xlsx", null, VALID_ZIP_BYTES)))
                .isInstanceOf(TemplateAlreadyExistsException.class);
    }

    @Test
    void shouldUploadXlsxTemplateAndExtractVariablesViaExcelEngine() {
        when(persistencePort.existsByCode("planilha")).thenReturn(false);
        when(excelEnginePort.extractVariables(VALID_ZIP_BYTES)).thenReturn(List.of());
        when(persistencePort.save(any(DocumentTemplate.class), eq(VALID_ZIP_BYTES)))
                .thenAnswer(inv -> inv.getArgument(0));

        DocumentTemplate saved = useCase.execute(new UploadTemplateCommand(
                "   ", "Planilha", null, "planilha.xlsx", null, VALID_ZIP_BYTES));

        assertThat(saved.getType()).isEqualTo(TemplateType.XLSX);
        assertThat(saved.getCode()).isEqualTo("planilha");
        verify(excelEnginePort).extractVariables(VALID_ZIP_BYTES);
    }
}
