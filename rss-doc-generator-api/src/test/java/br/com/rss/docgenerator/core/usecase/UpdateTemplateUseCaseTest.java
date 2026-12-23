package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import br.com.rss.docgenerator.core.ports.in.UpdateTemplateInputPort.UpdateTemplateCommand;
import br.com.rss.docgenerator.core.ports.out.ExcelTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.OpenDocumentTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import br.com.rss.docgenerator.core.ports.out.TextTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.WordTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.validator.TemplateFileValidator;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpdateTemplateUseCaseTest {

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

    private UpdateTemplateUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new UpdateTemplateUseCase(
                persistencePort,
                wordEnginePort,
                excelEnginePort,
                openDocumentEnginePort,
                textEnginePort,
                new TemplateFileValidator(),
                auditLogRecorder);
    }

    @Test
    void shouldUpdateMetadataOnlyWithoutReplacingFile() {
        DocumentTemplate existing = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .name("Contrato v1")
                .type(TemplateType.DOCX)
                .originalFileName("contrato.docx")
                .storageFileId("gridfs-1")
                .variables(List.of(TemplateVariable.simple("cliente", VariableKind.TEXT)))
                .build();

        when(persistencePort.findById("tpl-1")).thenReturn(Optional.of(existing));
        when(persistencePort.update(any(DocumentTemplate.class), isNull()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DocumentTemplate updated = useCase.execute(new UpdateTemplateCommand(
                "tpl-1", null, "Contrato v2", "Nova descrição", null, null));

        assertThat(updated.getName()).isEqualTo("Contrato v2");
        assertThat(updated.getCode()).isEqualTo("contrato");
        assertThat(updated.getDescription()).isEqualTo("Nova descrição");
        assertThat(updated.getVariables()).hasSize(1);
        verifyNoInteractions(wordEnginePort, excelEnginePort, textEnginePort);
        verify(auditLogRecorder).recordTemplateEvent(AuditEventType.TEMPLATE_UPDATED, updated);
    }

    @Test
    void shouldReplaceFileAndReExtractVariables() {
        DocumentTemplate existing = DocumentTemplate.builder()
                .id("tpl-1")
                .code("email-aviso")
                .name("Email v1")
                .type(TemplateType.HTML)
                .originalFileName("v1.html")
                .storageFileId("gridfs-1")
                .build();

        byte[] newHtml = "<h1>${cliente} - ${protocolo}</h1>".getBytes(StandardCharsets.UTF_8);
        List<TemplateVariable> newVars = List.of(
                TemplateVariable.simple("cliente", VariableKind.TEXT),
                TemplateVariable.simple("protocolo", VariableKind.TEXT)
        );

        when(persistencePort.findById("tpl-1")).thenReturn(Optional.of(existing));
        when(textEnginePort.extractVariables(TemplateType.HTML, newHtml)).thenReturn(newVars);
        when(persistencePort.update(any(DocumentTemplate.class), eq(newHtml)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DocumentTemplate updated = useCase.execute(new UpdateTemplateCommand(
                "tpl-1", "email-aviso", "Email v2", null, "v2.html", newHtml));

        assertThat(updated.getOriginalFileName()).isEqualTo("v2.html");
        assertThat(updated.getVariables()).isEqualTo(newVars);
        verify(persistencePort).update(any(DocumentTemplate.class), eq(newHtml));
    }

    @Test
    void shouldRejectRenamingToExistingCode() {
        DocumentTemplate existing = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato-a")
                .name("Contrato A")
                .type(TemplateType.DOCX)
                .build();

        when(persistencePort.findById("tpl-1")).thenReturn(Optional.of(existing));
        when(persistencePort.existsByCode("contrato-b")).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute(new UpdateTemplateCommand(
                "tpl-1", "contrato-b", "Contrato A", null, null, null)))
                .isInstanceOf(TemplateAlreadyExistsException.class);
    }

    @Test
    void shouldUpdateDocxXlsxOdtFilesRenameToUniqueCodeAndThrowWhenNotFound() {
        byte[] validZip = new byte[]{0x50, 0x4B, 0x03, 0x04, 0x14, 0x00};
        DocumentTemplate existing = DocumentTemplate.builder()
                .id("tpl-1")
                .code("antigo")
                .name("Antigo")
                .type(TemplateType.DOCX)
                .build();

        when(persistencePort.findById("tpl-1")).thenReturn(Optional.of(existing));
        when(persistencePort.existsByCode("novo-codigo")).thenReturn(false);
        when(persistencePort.update(any(DocumentTemplate.class), any()))
                .thenAnswer(inv -> inv.getArgument(0));
        when(wordEnginePort.extractVariables(validZip)).thenReturn(List.of());
        when(excelEnginePort.extractVariables(validZip)).thenReturn(List.of());
        when(openDocumentEnginePort.extractVariables(TemplateType.ODT, validZip)).thenReturn(List.of());

        DocumentTemplate updatedDocx = useCase.execute(new UpdateTemplateCommand(
                "tpl-1", "novo-codigo", "Novo", "Desc", "a.docx", validZip));
        assertThat(updatedDocx.getCode()).isEqualTo("novo-codigo");

        useCase.execute(new UpdateTemplateCommand("tpl-1", "   ", "Xlsx", null, "a.xlsx", validZip));
        useCase.execute(new UpdateTemplateCommand("tpl-1", null, "Odt", null, "a.odt", validZip));
        useCase.execute(new UpdateTemplateCommand("tpl-1", null, "EmptyBytes", null, null, new byte[0]));

        when(persistencePort.findById("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute(new UpdateTemplateCommand(
                "missing", null, "Nome", null, null, null)))
                .isInstanceOf(br.com.rss.docgenerator.core.exception.TemplateNotFoundException.class);
    }
}
