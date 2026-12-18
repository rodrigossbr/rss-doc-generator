package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.SampleLogoAsset;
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
                .containsEntry("base64", SampleLogoAsset.PNG_DATA_URI)
                .containsEntry("width", 64)
                .containsEntry("height", 64);

        List<Map<String, Object>> paginas = (List<Map<String, Object>>) data.get("paginas");
        assertThat(paginas).hasSize(2);
        assertThat(paginas.get(0).get("titulo")).isEqualTo("Exemplo titulo 1");
        assertThat(paginas.get(1).get("titulo")).isEqualTo("Exemplo titulo 2");
        assertThat((Map<String, Object>) paginas.getFirst().get("foto")).containsKey("base64");

        assertThat((List<String>) data.get("topicos")).containsExactly("Item 1", "Item 2");
    }

    @Test
    void shouldRejectIncompatibleRequestedOutputFormat() {
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-2")
                .code("export-csv")
                .type(TemplateType.CSV)
                .variables(List.of(TemplateVariable.simple("nome", VariableKind.TEXT)))
                .build();

        when(persistencePort.findById("tpl-2")).thenReturn(Optional.of(template));

        assertThatThrownBy(() -> useCase.findById("tpl-2", OutputFormat.PDF))
                .isInstanceOf(IncompatibleOutputFormatException.class)
                .hasMessageContaining("CSV");
    }

    @Test
    void shouldThrowWhenTemplateNotFound() {
        when(persistencePort.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.findById("missing", null))
                .isInstanceOf(TemplateNotFoundException.class);

        when(persistencePort.findByCode("")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.findByCode(null, null))
                .isInstanceOf(TemplateNotFoundException.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldCoverTablesEmptySectionsListsWithFieldsAndNullOrEmptyVariables() {
        DocumentTemplate complex = DocumentTemplate.builder()
                .id("tpl-complex")
                .code("complexo")
                .type(TemplateType.DOCX)
                .variables(List.of(
                        new TemplateVariable("tabelaSimples", VariableKind.TABLE, true, List.of()),
                        new TemplateVariable("tabelaComCampos", VariableKind.TABLE, true, List.of(
                                TemplateVariable.simple("item", VariableKind.TEXT))),
                        new TemplateVariable("listaComCampos", VariableKind.LIST, true, List.of(
                                TemplateVariable.simple("codigo", VariableKind.TEXT))),
                        new TemplateVariable("blocoFlag", VariableKind.SECTION, false, List.of()),
                        TemplateVariable.simple("   ", VariableKind.TEXT),
                        TemplateVariable.simple(null, VariableKind.TEXT),
                        TemplateVariable.simple("colisao", VariableKind.TEXT),
                        TemplateVariable.simple("colisao.sub", VariableKind.TEXT)
                ))
                .build();

        when(persistencePort.findById("tpl-complex")).thenReturn(Optional.of(complex));
        TemplateExamplePayload payload = useCase.findById("tpl-complex", null);
        assertThat(payload.outputFormat()).isEqualTo(OutputFormat.DOCX);
        assertThat(payload.data().get("blocoFlag")).isEqualTo(true);
        assertThat((List<Map<String, Object>>) payload.data().get("tabelaSimples")).hasSize(2);
        assertThat((List<Map<String, Object>>) payload.data().get("tabelaComCampos")).hasSize(2);
        assertThat((List<Map<String, Object>>) payload.data().get("listaComCampos")).hasSize(2);

        DocumentTemplate emptyVars = DocumentTemplate.builder()
                .id("tpl-empty")
                .code("vazio")
                .type(TemplateType.TXT)
                .variables(null)
                .build();
        when(persistencePort.findById("tpl-empty")).thenReturn(Optional.of(emptyVars));
        assertThat(useCase.findById("tpl-empty", null).data()).isEmpty();
    }
}
