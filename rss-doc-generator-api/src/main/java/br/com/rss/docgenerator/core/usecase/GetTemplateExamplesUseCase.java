package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.TemplateExampleFile;
import br.com.rss.docgenerator.core.domain.TemplateExampleGuide;
import br.com.rss.docgenerator.core.domain.TemplateExampleGuide.SyntaxRule;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplesInputPort;
import br.com.rss.docgenerator.core.ports.out.TemplateSampleGeneratorOutputPort;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetTemplateExamplesUseCase implements GetTemplateExamplesInputPort {

    private final TemplateSampleGeneratorOutputPort sampleGeneratorPort;

    @Override
    public List<TemplateExampleGuide> findAll() {
        return Arrays.stream(TemplateType.values())
                .map(this::findByType)
                .toList();
    }

    @Override
    public TemplateExampleGuide findByType(TemplateType type) {
        return switch (type) {
            case DOCX -> buildDocxGuide();
            case XLSX -> buildXlsxGuide();
            case HTML -> buildHtmlGuide();
            case XML -> buildXmlGuide();
            case CSV -> buildCsvGuide();
            case TXT -> buildTxtGuide();
        };
    }

    @Override
    public TemplateExampleFile downloadByType(TemplateType type) {
        TemplateExampleGuide guide = findByType(type);
        byte[] content = type.isOfficeOpenXml()
                ? sampleGeneratorPort.generateSampleFile(type)
                : guide.sampleContent().getBytes(StandardCharsets.UTF_8);

        return new TemplateExampleFile(
                type,
                guide.fileName(),
                type.getMediaType(),
                content
        );
    }

    private TemplateExampleGuide buildDocxGuide() {
        Map<String, Object> sampleImage = new LinkedHashMap<>();
        sampleImage.put("base64", "data:image/png;base64,<BASE64_DA_IMAGEM>");
        sampleImage.put("width", 160);
        sampleImage.put("height", 60);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("cliente", "João da Silva");
        data.put("numero", "2026-001");
        data.put("logo", sampleImage);
        data.put("itens", List.of(
                Map.of("produto", "Consultoria Técnica", "valor", "R$ 2.500,00"),
                Map.of("produto", "Suporte Mensal", "valor", "R$ 800,00")
        ));
        data.put("paginas", List.of(
                Map.of("titulo", "Anexo 1 - Comprovante", "foto", sampleImage),
                Map.of("titulo", "Anexo 2 - Assinatura", "foto", sampleImage)
        ));

        return new TemplateExampleGuide(
                TemplateType.DOCX,
                "POI-TL",
                "exemplo-template.docx",
                TemplateType.DOCX.getMediaType(),
                "Template Word (.docx) compatível com geração em DOCX e PDF. Suporta texto, imagens em Base64, "
                        + "tabelas dinâmicas e blocos repetíveis que geram múltiplas páginas.",
                List.of(
                        new SyntaxRule("{{campo}}", "Substituição de texto simples (ex.: {{cliente}}, {{empresa.nome}})."),
                        new SyntaxRule("{{@imagem}}", "Imagem preenchida via Base64 (Data URI ou objeto {base64, width, height})."),
                        new SyntaxRule("{{*lista}}", "Lista com marcadores a partir de um array de strings."),
                        new SyntaxRule("{{itens}} + [campo]", "Em tabela: coloque {{itens}} na linha acima e [campo] nas células da linha modelo."),
                        new SyntaxRule("{{?paginas}}...{{/paginas}}", "Bloco repetível (coloque quebra de página dentro do bloco para gerar N páginas dinâmicas).")
                ),
                null,
                data
        );
    }

    private TemplateExampleGuide buildXlsxGuide() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("empresa", "RSS Tech");
        data.put("itens", List.of(
                Map.of("produto", "Notebook Pro", "valor", 5500),
                Map.of("produto", "Monitor 4K", "valor", 1800)
        ));

        return new TemplateExampleGuide(
                TemplateType.XLSX,
                "JXLS",
                "exemplo-template.xlsx",
                TemplateType.XLSX.getMediaType(),
                "Template Excel (.xlsx) preservando estilos, fórmulas e gráficos. Usa expressões ${...} nas células "
                        + "e comentários JXLS (jx:area / jx:each) para definir áreas e listas dinâmicas.",
                List.of(
                        new SyntaxRule("jx:area(lastCell=\"B3\")", "Comentário obrigatório na célula inicial (A1) delimitando toda a área do template."),
                        new SyntaxRule("${variavel}", "Expressão JEXL na célula (ex.: ${empresa})."),
                        new SyntaxRule("jx:each(items=\"itens\" var=\"item\" lastCell=\"B3\")", "Comentário na primeira célula da linha repetível para iterar listas."),
                        new SyntaxRule("${item.campo}", "Acesso aos campos de cada elemento dentro do bloco jx:each.")
                ),
                null,
                data
        );
    }

    private TemplateExampleGuide buildHtmlGuide() {
        String sample = """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <head>
                  <meta charset="UTF-8">
                  <title>Resumo do Pedido</title>
                </head>
                <body>
                  <h1>Olá, ${cliente}!</h1>
                  <p>Confira os itens do seu pedido <strong>${numero}</strong>:</p>
                  <ul>
                  <#list itens as item>
                    <li>${item.produto} — ${item.valor}</li>
                  </#list>
                  </ul>
                  <#if observacao?has_content>
                  <p><em>Observação: ${observacao}</em></p>
                  </#if>
                </body>
                </html>
                """;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("cliente", "João da Silva");
        data.put("numero", "PED-2026-01");
        data.put("observacao", "Entrega prioritária");
        data.put("itens", List.of(
                Map.of("produto", "Plano Enterprise", "valor", "R$ 499,00"),
                Map.of("produto", "Treinamento", "valor", "R$ 300,00")
        ));

        return new TemplateExampleGuide(
                TemplateType.HTML,
                "FreeMarker (HTML auto-escape)",
                "exemplo-template.html",
                TemplateType.HTML.getMediaType(),
                "Template HTML (ideal para e-mails) com auto-escape automático contra XSS e suporte a loops e condicionais.",
                List.of(
                        new SyntaxRule("${variavel}", "Interpolação com auto-escape HTML."),
                        new SyntaxRule("<#list itens as item>...</#list>", "Iteração sobre listas de objetos."),
                        new SyntaxRule("<#if condicao>...</#if>", "Exibição condicional de blocos HTML."),
                        new SyntaxRule("${campo!\"\"}", "Valor padrão caso o campo não seja enviado.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildXmlGuide() {
        String sample = """
                <?xml version="1.0" encoding="UTF-8"?>
                <pedido id="${numero}">
                  <cliente>${cliente}</cliente>
                  <itens>
                  <#list itens as item>
                    <item codigo="${item.codigo}">
                      <descricao>${item.descricao}</descricao>
                      <valor>${item.valor}</valor>
                    </item>
                  </#list>
                  </itens>
                </pedido>
                """;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("numero", "PED-2026-01");
        data.put("cliente", "ACME & Associados");
        data.put("itens", List.of(
                Map.of("codigo", "SKU-01", "descricao", "Serviço de Integração", "valor", "1250.00")
        ));

        return new TemplateExampleGuide(
                TemplateType.XML,
                "FreeMarker (XML auto-escape)",
                "exemplo-template.xml",
                TemplateType.XML.getMediaType(),
                "Template XML para integrações entre serviços, com auto-escape automático de caracteres especiais (&, <, >).",
                List.of(
                        new SyntaxRule("${variavel}", "Interpolação com auto-escape XML válido."),
                        new SyntaxRule("<#list itens as item>...</#list>", "Geração dinâmica de nós XML repetidos."),
                        new SyntaxRule("<#if condicao>...</#if>", "Inclusão opcional de tags XML.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildCsvGuide() {
        String sample = """
                codigo;produto;valor
                <#list itens as item>${item.codigo};${item.produto};${item.valor}
                </#list>""";

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("itens", List.of(
                Map.of("codigo", "SKU-01", "produto", "Notebook Pro", "valor", "5500.00"),
                Map.of("codigo", "SKU-02", "produto", "Monitor 4K", "valor", "1800.00")
        ));

        return new TemplateExampleGuide(
                TemplateType.CSV,
                "FreeMarker (PlainText)",
                "exemplo-template.csv",
                TemplateType.CSV.getMediaType(),
                "Template CSV sem escape HTML/XML, ideal para exportações tabulares e cargas de dados.",
                List.of(
                        new SyntaxRule("<#list itens as item>...</#list>", "Gera uma linha por item mantendo o separador definido (; ou ,)."),
                        new SyntaxRule("${item.campo}", "Preenche cada coluna sem alterar caracteres especiais.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildTxtGuide() {
        String sample = """
                RELATÓRIO DE ATENDIMENTO
                Cliente: ${cliente}
                <#if vip>Categoria: CLIENTE VIP
                </#if>
                Itens:
                <#list itens as item>- ${item.descricao}: ${item.valor}
                </#list>""";

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("cliente", "João da Silva");
        data.put("vip", true);
        data.put("itens", List.of(
                Map.of("descricao", "Atendimento Inicial", "valor", "R$ 200,00"),
                Map.of("descricao", "Revisão Final", "valor", "R$ 150,00")
        ));

        return new TemplateExampleGuide(
                TemplateType.TXT,
                "FreeMarker (PlainText)",
                "exemplo-template.txt",
                TemplateType.TXT.getMediaType(),
                "Template texto puro (.txt) para mensagens, relatórios simples ou arquivos posicionais.",
                List.of(
                        new SyntaxRule("${variavel}", "Substituição direta em texto puro UTF-8."),
                        new SyntaxRule("<#if flag>...</#if>", "Blocos condicionais."),
                        new SyntaxRule("<#list itens as item>...</#list>", "Repetição de linhas de texto.")
                ),
                sample,
                data
        );
    }
}
