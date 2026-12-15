package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateExamplePayload;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.IncompatibleOutputFormatException;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import br.com.rss.docgenerator.core.validator.OutputFormatValidator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetTemplateExamplePayloadUseCaseTest {

    @Mock
    private TemplatePersistenceOutputPort persistencePort;

    private GetTemplateExamplePayloadUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetTemplateExamplePayloadUseCase(persistencePort, new OutputFormatValidator());
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldBuildNestedExamplePayloadForWordTemplateWithImagesSectionsAndLists() {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato-padrao")
                .name("Contrato Padrão")
                .type(TemplateType.DOCX)
                .variables(List.of(
                        TemplateVariable.simple("cliente", VariableKind.TEXT),
                        TemplateVariable.simple("empresa.nome", VariableKind.TEXT),
                        TemplateVariable.simple("empresa.cnpj", VariableKind.TEXT),
                        TemplateVariable.simple("logo", VariableKind.IMAGE),
                        new TemplateVariable("paginas", VariableKind.SECTION, true, List.of(
                                TemplateVariable.simple("titulo", VariableKind.TEXT),
                                TemplateVariable.simple("foto", VariableKind.IMAGE)
                        )),
                        TemplateVariable.simple("topicos", VariableKind.LIST)
                ))
                .build();

        when(persistencePort.findByCode("contrato-padrao")).thenReturn(Optional.of(template));

        TemplateExamplePayload payload = useCase.findByCode("CONTRATO-PADRAO", OutputFormat.PDF);

        assertThat(payload.templateId()).isEqualTo("tpl-1");
        assertThat(payload.code()).isEqualTo("contrato-padrao");
        assertThat(payload.outputFormat()).isEqualTo(OutputFormat.PDF);
        assertThat(payload.fileName()).isEqualTo("contrato-padrao");
        assertThat(payload.storeCopy()).isFalse();

        Map<String, Object> data = payload.data();
        assertThat(data.get("cliente")).isEqualTo("Exemplo cliente");
        assertThat((Map<String, Object>) data.get("empresa"))
                .containsEntry("nome", "Exemplo nome")
                .containsEntry("cnpj", "Exemplo cnpj");
        assertThat((Map<String, Object>) data.get("logo"))
                .containsKeys("base64", "width", "height");

        List<Map<String, Object>> paginas = (List<Map<String, Object>>) data.get("paginas");
        assertThat(paginas).hasSize(1);
        assertThat(paginas.getFirst().get("titulo")).isEqualTo("Exemplo titulo");
        assertThat((Map<String, Object>) paginas.getFirst().get("foto")).containsKey("base64");

        assertThat((List<String>) data.get("topicos")).containsExactly("Item 1", "Item 2");
    }

    @Test
    void shouldRejectIncompatibleRequestedOutputFormat() {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-2")
                .code("email-aviso")
                .type(TemplateType.HTML)
                .variables(List.of(TemplateVariable.simple("nome", VariableKind.TEXT)))
                .build();

        when(persistencePort.findById("tpl-2")).thenReturn(Optional.of(template));

        assertThatThrownBy(() -> useCase.findById("tpl-2", OutputFormat.PDF))
                .isInstanceOf(IncompatibleOutputFormatException.class)
                .hasMessageContaining("Word (.docx)");
    }

    @Test
    void shouldThrowWhenTemplateNotFound() {
        when(persistencePort.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.findById("missing", null))
                .isInstanceOf(TemplateNotFoundException.class);
    }
}
