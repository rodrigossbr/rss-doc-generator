package br.com.rss.docgenerator.adapters.out.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.Test;

class FreeMarkerTextTemplateEngineAdapterTest {

    private final FreeMarkerTextTemplateEngineAdapter adapter = new FreeMarkerTextTemplateEngineAdapter();

    @Test
    void shouldRenderHtmlWithAutoEscapingAndList() {
        String template = """
                <html>
                  <body>
                    <h1>Olá ${cliente}</h1>
                    <ul>
                    <#list itens as item>
                      <li>${item.nome} - ${item.valor}</li>
                    </#list>
                    </ul>
                  </body>
                </html>
                """;

        byte[] rendered = adapter.render(
                TemplateType.HTML,
                template.getBytes(StandardCharsets.UTF_8),
                Map.of(
                        "cliente", "<b>Rodrigo</b>",
                        "itens", List.of(
                                Map.of("nome", "Plano Pro", "valor", "R$ 99,00"),
                                Map.of("nome", "Add-on & Extra", "valor", "R$ 29,00")
                        )
                ));

        String html = new String(rendered, StandardCharsets.UTF_8);
        assertThat(html).contains("Olá &lt;b&gt;Rodrigo&lt;/b&gt;");
        assertThat(html).contains("<li>Plano Pro - R$ 99,00</li>");
        assertThat(html).contains("<li>Add-on &amp; Extra - R$ 29,00</li>");
    }

    @Test
    void shouldConvertPageBreakMarkerOnlyInHtmlTemplates() {
        String htmlTemplate = "<p>Capa</p><p>[[PAGE_BREAK]]</p><section>Página 2</section>[[PAGE_BREAK]]<p>Página 3</p>";
        byte[] htmlRendered = adapter.render(
                TemplateType.HTML,
                htmlTemplate.getBytes(StandardCharsets.UTF_8),
                Map.of());
        String html = new String(htmlRendered, StandardCharsets.UTF_8);

        assertThat(html).doesNotContain("[[PAGE_BREAK]]");
        assertThat(html).doesNotContain("<p><div");
        assertThat(html.split("break-before: page;", -1)).hasSize(3);

        String txtTemplate = "Linha 1\n[[PAGE_BREAK]]\nLinha 2";
        String txt = new String(
                adapter.render(TemplateType.TXT, txtTemplate.getBytes(StandardCharsets.UTF_8), Map.of()),
                StandardCharsets.UTF_8);
        assertThat(txt).contains("[[PAGE_BREAK]]");
    }

    @Test
    void shouldRenderXmlWithAutoEscaping() {
        String template = """
                <pedido id="${id}">
                  <cliente>${cliente}</cliente>
                  <itens>
                  <#list itens as item>
                    <item codigo="${item.codigo}">${item.descricao}</item>
                  </#list>
                  </itens>
                </pedido>
                """;

        byte[] rendered = adapter.render(
                TemplateType.XML,
                template.getBytes(StandardCharsets.UTF_8),
                Map.of(
                        "id", "PED-10",
                        "cliente", "ACME & Co",
                        "itens", List.of(Map.of("codigo", "A1", "descricao", "Peça <especial>"))
                ));

        String xml = new String(rendered, StandardCharsets.UTF_8);
        assertThat(xml).contains("<pedido id=\"PED-10\">");
        assertThat(xml).contains("<cliente>ACME &amp; Co</cliente>");
        assertThat(xml).contains("<item codigo=\"A1\">Peça &lt;especial&gt;</item>");
    }

    @Test
    void shouldRenderCsvWithoutHtmlEscaping() {
        String template = """
                nome;empresa;valor
                <#list linhas as l>${l.nome};${l.empresa};${l.valor}
                </#list>""";

        byte[] rendered = adapter.render(
                TemplateType.CSV,
                template.getBytes(StandardCharsets.UTF_8),
                Map.of("linhas", List.of(
                        Map.of("nome", "Ana", "empresa", "A & B", "valor", "100.00"),
                        Map.of("nome", "Bruno", "empresa", "C & D", "valor", "250.50")
                )));

        String csv = new String(rendered, StandardCharsets.UTF_8);
        assertThat(csv).contains("Ana;A & B;100.00");
        assertThat(csv).contains("Bruno;C & D;250.50");
    }

    @Test
    void shouldRenderTxtWithConditional() {
        String template = "Olá ${cliente}!<#if vip> [CLIENTE VIP]</#if>";

        byte[] rendered = adapter.render(
                TemplateType.TXT,
                template.getBytes(StandardCharsets.UTF_8),
                Map.of("cliente", "Rodrigo", "vip", true));

        assertThat(new String(rendered, StandardCharsets.UTF_8))
                .isEqualTo("Olá Rodrigo! [CLIENTE VIP]");
    }

    @Test
    void shouldExtractVariablesIncludingListsBuiltinsAndConditionals() {
        String template = """
                <#-- comentario com ${ignorar} -->
                <#assign interno = "fixo">
                <h1>${cliente?upper_case}</h1>
                <#if exibirResumo>
                  <p>${resumo!""}</p>
                </#if>
                <#list itens as item>
                  <li>${item.produto} - ${item.preco}</li>
                </#list>
                <span>${interno}</span>
                """;

        List<TemplateVariable> variables = adapter.extractVariables(
                TemplateType.HTML,
                template.getBytes(StandardCharsets.UTF_8));

        assertThat(variables)
                .extracting(TemplateVariable::name, TemplateVariable::kind, TemplateVariable::repeatable)
                .containsExactly(
                        Tuple.tuple("cliente", VariableKind.TEXT, false),
                        Tuple.tuple("resumo", VariableKind.TEXT, false),
                        Tuple.tuple("exibirResumo", VariableKind.SECTION, false),
                        Tuple.tuple("itens", VariableKind.LIST, true)
                );

        TemplateVariable itensVar = variables.get(3);
        assertThat(itensVar.fields()).extracting(TemplateVariable::name)
                .containsExactly("produto", "preco");
    }

    @Test
    void shouldClassifyHtmlImgSrcVariablesAsImages() {
        String template = """
                <html>
                  <body>
                    <img src="${logo}" alt="Logo" />
                    <img alt="Banner" src='${banner!""}' />
                    <img src="https://static.example.com/fixo.png" alt="Fixo" />
                    <h1>${titulo}</h1>
                    <#list lista as trecho>
                      <img src="${trecho.logo}" alt="Item" />
                      <p>${trecho.texto}</p>
                    </#list>
                  </body>
                </html>
                """;

        List<TemplateVariable> variables = adapter.extractVariables(
                TemplateType.HTML,
                template.getBytes(StandardCharsets.UTF_8));

        assertThat(variables)
                .extracting(TemplateVariable::name, TemplateVariable::kind)
                .containsExactly(
                        Tuple.tuple("logo", VariableKind.IMAGE),
                        Tuple.tuple("banner", VariableKind.IMAGE),
                        Tuple.tuple("titulo", VariableKind.TEXT),
                        Tuple.tuple("lista", VariableKind.LIST)
                );

        TemplateVariable lista = variables.get(3);
        assertThat(lista.fields())
                .extracting(TemplateVariable::name, TemplateVariable::kind)
                .containsExactly(
                        Tuple.tuple("logo", VariableKind.IMAGE),
                        Tuple.tuple("texto", VariableKind.TEXT)
                );
    }

    @Test
    void shouldClassifyBareBooleanConditionOperandsAsSections() {
        String template = """
                <#if vip>vip</#if>
                <#if (habilitado && ativo)>ativo</#if>
                <#if observacao?has_content>${observacao}</#if>
                <#if categoria == "VIP">categoria</#if>
                <#list itens as item><#if item.disponivel>${item.nome}</#if></#list>
                """;

        List<TemplateVariable> variables = adapter.extractVariables(
                TemplateType.TXT,
                template.getBytes(StandardCharsets.UTF_8));

        assertThat(variables)
                .extracting(TemplateVariable::name, TemplateVariable::kind)
                .contains(
                        Tuple.tuple("vip", VariableKind.SECTION),
                        Tuple.tuple("habilitado", VariableKind.SECTION),
                        Tuple.tuple("ativo", VariableKind.SECTION),
                        Tuple.tuple("observacao", VariableKind.TEXT),
                        Tuple.tuple("categoria", VariableKind.TEXT),
                        Tuple.tuple("itens", VariableKind.LIST)
                );
        TemplateVariable itens = variables.stream()
                .filter(variable -> variable.name().equals("itens"))
                .findFirst()
                .orElseThrow();
        assertThat(itens.fields())
                .extracting(TemplateVariable::name, TemplateVariable::kind)
                .containsExactly(
                        Tuple.tuple("nome", VariableKind.TEXT),
                        Tuple.tuple("disponivel", VariableKind.SECTION)
                );
    }

    @Test
    void shouldIncludeFreeMarkerCauseWhenRenderingFails() {
        String template = "<#if vip>VIP</#if>";

        assertThatThrownBy(() -> adapter.render(
                TemplateType.TXT,
                template.getBytes(StandardCharsets.UTF_8),
                Map.of("vip", "Exemplo vip")))
                .isInstanceOf(DocumentGenerationException.class)
                .hasMessageContaining("Falha ao processar o template TXT (.txt).")
                .hasMessageContaining("Expected a boolean")
                .hasMessageContaining("vip");
    }

    @Test
    void shouldRejectInvalidFreeMarkerSyntaxOnExtract() {
        String brokenTemplate = "<#if aberto>sem fechamento";

        assertThatThrownBy(() -> adapter.extractVariables(
                TemplateType.HTML,
                brokenTemplate.getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("Sintaxe inválida");
    }

    @Test
    void shouldBlockNewBuiltinForSstiProtection() {
        String malicious = "<#assign ex=\"freemarker.template.utility.Execute\"?new()>${ex(\"whoami\")}";

        assertThatThrownBy(() -> adapter.render(
                TemplateType.TXT,
                malicious.getBytes(StandardCharsets.UTF_8),
                Map.of()))
                .isInstanceOf(DocumentGenerationException.class);
    }

    @Test
    void shouldCoverUnsupportedTypeNullDataNestedVarsAndInvalidXmlSource() {
        assertThat(adapter.render(TemplateType.TXT, "fixo".getBytes(StandardCharsets.UTF_8), null))
                .isEqualTo("fixo".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> adapter.render(TemplateType.DOCX, "x".getBytes(StandardCharsets.UTF_8), Map.of()))
                .isInstanceOf(DocumentGenerationException.class);

        assertThatThrownBy(() -> adapter.extractVariablesFromXmlSource("<#if aberto>", TemplateType.ODT))
                .isInstanceOf(InvalidTemplateFileException.class);

        String complex = """
                <#assign localVar = "ok">
                <#assign localObj = {"a": 1}>
                ${empresa.nome} ${localObj.a}
                <#if flag && true>${localVar}</#if>
                <#list grupos as g>${g} ${g.codigo}</#list>
                <#list mapa as chave, valor>${chave}=${valor.item}</#list>
                """;
        List<TemplateVariable> vars = adapter.extractVariables(
                TemplateType.TXT, complex.getBytes(StandardCharsets.UTF_8));
        assertThat(vars).extracting(TemplateVariable::name)
                .contains("empresa.nome", "flag", "grupos", "mapa");
    }
}
