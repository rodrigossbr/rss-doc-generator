package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.SampleLogoAsset;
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

    private static final String SAMPLE_LOGO_DATA_URI = SampleLogoAsset.PNG_DATA_URI;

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
            case ODT -> buildOdtGuide();
            case XLSX -> buildXlsxGuide();
            case ODS -> buildOdsGuide();
            case HTML -> buildHtmlGuide();
            case XML -> buildXmlGuide();
            case CSV -> buildCsvGuide();
            case TXT -> buildTxtGuide();
        };
    }

    @Override
    public TemplateExampleFile downloadByType(TemplateType type) {
        TemplateExampleGuide guide = findByType(type);
        byte[] content = type.isZipArchive()
                ? sampleGeneratorPort.generateSampleFile(type)
                : guide.sampleContent().getBytes(StandardCharsets.UTF_8);

        return new TemplateExampleFile(
                type,
                guide.fileName(),
                type.getMediaType(),
                content
        );
    }

    private List<Map<String, Object>> buildVisualLista() {
        Map<String, Object> item1 = new LinkedHashMap<>();
        item1.put("logo", SAMPLE_LOGO_DATA_URI);
        item1.put("titulo", "Anexo 1 - Comprovante");
        item1.put("texto", "Conteúdo centralizado renderizado com imagem, título e texto.");

        Map<String, Object> item2 = new LinkedHashMap<>();
        item2.put("logo", SAMPLE_LOGO_DATA_URI);
        item2.put("titulo", "Anexo 2 - Termo Final");
        item2.put("texto", "Segundo item da lista renderizado em uma nova página.");

        return List.of(item1, item2);
    }

    private List<Map<String, Object>> buildTextLista() {
        Map<String, Object> item1 = new LinkedHashMap<>();
        item1.put("titulo", "Observação 1 - Conferência");
        item1.put("texto", "Registro validado automaticamente pelo sistema.");

        Map<String, Object> item2 = new LinkedHashMap<>();
        item2.put("titulo", "Observação 2 - Conclusão");
        item2.put("texto", "Segundo registro sequencial da listagem.");

        return List.of(item1, item2);
    }

    private TemplateExampleGuide buildDocxGuide() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Contrato de Prestação de Serviços");
        data.put("textoCentral", "Documento emitido eletronicamente pelo RSS Document Generator.");
        data.put("cliente", "João da Silva");
        data.put("numero", "2026-001");
        data.put("itens", List.of(
                Map.of("produto", "Consultoria Técnica", "valor", "R$ 2.500,00"),
                Map.of("produto", "Suporte Mensal", "valor", "R$ 800,00")
        ));
        data.put("lista", buildVisualLista());

        return new TemplateExampleGuide(
                TemplateType.DOCX,
                "POI-TL + Gotenberg (PDF / PDF/A / PDF/UA)",
                "exemplo-template.docx",
                TemplateType.DOCX.getMediaType(),
                "Template Word (.docx) com suporte a imagens Base64, tabela dinâmica, lista repetível "
                        + "e marcador de quebra de página [[PAGE_BREAK]].",
                List.of(
                        new SyntaxRule("{{campo}} / {{@logo}}",
                                "Texto simples e imagem Base64 (Data URI ou objeto {base64, width, height})."),
                        new SyntaxRule("{{itens}} + [campo]",
                                "Em tabela: coloque {{itens}} na linha do cabeçalho (ex.: Produto{{itens}}) "
                                        + "e [campo] na linha abaixo, evitando linhas em branco."),
                        new SyntaxRule("{{?lista}}...{{/lista}}",
                                "Bloco repetível para cada elemento do array 'lista' (sequencial por padrão)."),
                        new SyntaxRule("[[PAGE_BREAK]]",
                                "Marcador fixo de quebra de página (não entra no JSON): use em qualquer ponto "
                                        + "do documento ou dentro de {{?lista}} para gerar 1 página por item.")
                ),
                null,
                data
        );
    }

    private TemplateExampleGuide buildOdtGuide() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Certidão de Regularidade");
        data.put("textoCentral", "Certificamos para os devidos fins que o requerente encontra-se regular.");
        data.put("numero", "2026/0042");
        data.put("orgao", "Secretaria Municipal de Administração");
        data.put("interessado", "Maria Oliveira");
        data.put("itens", List.of(
                Map.of("descricao", "Taxa de Protocolo", "valor", "R$ 0,00 (Isento)"),
                Map.of("descricao", "Emissão Digital", "valor", "Concluída")
        ));
        data.put("lista", buildVisualLista());

        return new TemplateExampleGuide(
                TemplateType.ODT,
                "OpenDocument (ISO/IEC 26300) + FreeMarker XML + Gotenberg",
                "exemplo-template.odt",
                TemplateType.ODT.getMediaType(),
                "Template OpenDocument Text (.odt — LibreOffice Writer) com suporte a imagens Base64, "
                        + "listas XML-válidas e marcador de quebra de página [[PAGE_BREAK]].",
                List.of(
                        new SyntaxRule("${variavel} / ${@logo}",
                                "Texto com auto-escape XML e imagem Base64 (Data URI ou objeto {base64})."),
                        new SyntaxRule("[#list lista as trecho]...[/#list]",
                                "Sintaxe XML-válida (abre e edita no LibreOffice Writer sem erro)."),
                        new SyntaxRule("[[PAGE_BREAK]]",
                                "Marcador fixo de quebra de página nativa ODF (não entra no JSON): use em "
                                        + "qualquer lugar ou dentro de [#list] para iniciar nova página.")
                ),
                null,
                data
        );
    }

    private TemplateExampleGuide buildXlsxGuide() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Relatório Financeiro Consolidado");
        data.put("textoCentral", "Demonstrativo dos itens faturados no período.");
        data.put("empresa", "RSS Tech");
        data.put("itens", List.of(
                Map.of("produto", "Notebook Pro", "valor", 5500),
                Map.of("produto", "Monitor 4K", "valor", 1800)
        ));
        data.put("lista", buildVisualLista());

        return new TemplateExampleGuide(
                TemplateType.XLSX,
                "JXLS + Apache POI Images + Gotenberg (PDF / PDF/A / PDF/UA)",
                "exemplo-template.xlsx",
                TemplateType.XLSX.getMediaType(),
                "Template Excel (.xlsx) com preservação de estilos/fórmulas, listas dinâmicas jx:each e "
                        + "conversão automática de imagens Base64 (${@logo}) para imagens nativas na planilha.",
                List.of(
                        new SyntaxRule("${@logo} / ${@trecho.logo}",
                                "Recebe Base64 (Data URI ou {base64, width, height}) e embute como imagem binária "
                                        + "nativa ancorada na célula (inclusive dentro de jx:each)."),
                        new SyntaxRule("jx:area(lastCell=\"C11\")",
                                "Comentário obrigatório na célula inicial (A1) delimitando toda a área do template."),
                        new SyntaxRule("jx:each(items=\"itens\" var=\"item\" lastCell=\"C7\")",
                                "Repete linhas da tabela dinamicamente para cada elemento do array."),
                        new SyntaxRule("multisheet=\"sheetNames\"",
                                "Opcional no jx:each para gerar uma aba separada na planilha por item.")
                ),
                null,
                data
        );
    }

    private TemplateExampleGuide buildOdsGuide() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Balancete Orçamentário 2026");
        data.put("textoCentral", "Resumo das rubricas executadas no exercício.");
        data.put("orgao", "Controladoria Geral");
        data.put("exercicio", "2026");
        data.put("itens", List.of(
                Map.of("rubrica", "3390.30 - Material de Consumo", "valor", "R$ 45.000,00"),
                Map.of("rubrica", "3390.39 - Serviços de Terceiros", "valor", "R$ 120.000,00")
        ));
        data.put("lista", buildVisualLista());

        return new TemplateExampleGuide(
                TemplateType.ODS,
                "OpenDocument (ISO/IEC 26300) + FreeMarker XML + Gotenberg",
                "exemplo-template.ods",
                TemplateType.ODS.getMediaType(),
                "Template OpenDocument Spreadsheet (.ods — LibreOffice Calc) com listas XML-válidas e "
                        + "conversão automática de imagens Base64 (${@logo}) para imagens binárias nativas (Pictures/).",
                List.of(
                        new SyntaxRule("${@logo} / ${@trecho.logo}",
                                "Recebe Base64 (Data URI ou {base64, width, height}) e grava a imagem binária "
                                        + "nativa em Pictures/ no pacote ODF, ancorada na célula."),
                        new SyntaxRule("[#list itens as item]...[/#list]",
                                "Sintaxe XML-válida (abre no LibreOffice Calc sem erro): repete linhas dinamicamente."),
                        new SyntaxRule("${variavel}",
                                "Interpolação em células de texto com auto-escape XML válido.")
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
                  <title>${titulo}</title>
                  <style>
                    body { font-family: Arial, sans-serif; max-width: 720px; margin: 0 auto; padding: 24px; }
                    .hint { font-size: 12px; color: #555; font-style: italic; margin: 16px 0 8px; }
                    header, .trecho { text-align: center; }
                    header img, .trecho img { width: 64px; height: 64px; }
                    .trecho { padding: 20px 16px; margin-top: 16px; border-top: 1px solid #e0e0e0; }
                  </style>
                </head>
                <body>
                  <#-- GUIA RÁPIDO: auto-escape HTML contra XSS, imagens Base64 e marcador [[PAGE_BREAK]] -->
                  <p class="hint">1. Cabeçalho — imagem em Base64, título e texto centralizados:</p>
                  <header>
                    <img src="${logo}" alt="Logo" />
                    <h1>${titulo}</h1>
                    <p>${textoCentral}</p>
                  </header>

                  <p class="hint">2. Dados simples, lista de itens e bloco condicional:</p>
                  <p>Olá, <strong>${cliente}</strong>! Confira os itens do seu pedido <strong>${numero}</strong>:</p>
                  <ul>
                  <#list itens as item>
                    <li>${item.produto} — ${item.valor}</li>
                  </#list>
                  </ul>
                  <#if observacao?has_content>
                  <p><em>Observação: ${observacao}</em></p>
                  </#if>

                  <#-- 3. Lista com [[PAGE_BREAK]]: remova [[PAGE_BREAK]] para exibir um abaixo do outro -->
                  <p class="hint">3. Lista ('lista') com quebra de página — cada item inicia em nova página
                    ao converter para PDF (remova o marcador de quebra para mantê-los na mesma página):</p>
                  <#list lista as trecho>
                  [[PAGE_BREAK]]
                  <section class="trecho">
                    <img src="${trecho.logo}" alt="Logo" />
                    <h2>${trecho.titulo}</h2>
                    <p>${trecho.texto}</p>
                  </section>
                  </#list>
                </body>
                </html>
                """;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Resumo do Pedido");
        data.put("textoCentral", "Agradecemos pela preferência! Abaixo estão os detalhes da sua solicitação.");
        data.put("cliente", "João da Silva");
        data.put("numero", "PED-2026-01");
        data.put("observacao", "Entrega prioritária");
        data.put("itens", List.of(
                Map.of("produto", "Plano Enterprise", "valor", "R$ 499,00"),
                Map.of("produto", "Treinamento", "valor", "R$ 300,00")
        ));
        data.put("lista", buildVisualLista());

        return new TemplateExampleGuide(
                TemplateType.HTML,
                "FreeMarker (HTML auto-escape) + Gotenberg Chromium (PDF / PDF/A / PDF/UA)",
                "exemplo-template.html",
                TemplateType.HTML.getMediaType(),
                "Template HTML com suporte a imagens Base64, condicionais, listas e marcador de "
                        + "quebra de página [[PAGE_BREAK]] para exportação em PDF/PDF-A.",
                List.of(
                        new SyntaxRule("${variavel} / <img src=\"${logo}\" />",
                                "Interpolação segura com auto-escape HTML e imagens Base64 via Data URI."),
                        new SyntaxRule("<#list lista as trecho>...</#list>",
                                "Renderiza blocos dinâmicos para cada elemento do array."),
                        new SyntaxRule("[[PAGE_BREAK]]",
                                "Marcador fixo convertido em quebra de página CSS (break-before: page) no PDF; "
                                        + "não entra no JSON.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildXmlGuide() {
        String sample = """
                <?xml version="1.0" encoding="UTF-8"?>
                <!-- GUIA RÁPIDO (XML): formato de dados estruturados com auto-escape automático (&, <, >) -->
                <documento id="${numero}">
                  <cabecalho>
                    <titulo>${titulo}</titulo>
                    <textoCentral>${textoCentral}</textoCentral>
                  </cabecalho>
                  <cliente>${cliente}</cliente>
                  <itens>
                  <#list itens as item>
                    <item codigo="${item.codigo}">
                      <descricao>${item.descricao}</descricao>
                      <valor>${item.valor}</valor>
                    </item>
                  </#list>
                  </itens>
                  <lista>
                  <#list lista as trecho>
                    <registro>
                      <titulo>${trecho.titulo}</titulo>
                      <texto>${trecho.texto}</texto>
                    </registro>
                  </#list>
                  </lista>
                </documento>
                """;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("numero", "PED-2026-01");
        data.put("titulo", "Pedido Eletrônico de Serviços");
        data.put("textoCentral", "Documento XML estruturado gerado automaticamente.");
        data.put("cliente", "ACME & Associados");
        data.put("itens", List.of(
                Map.of("codigo", "SKU-01", "descricao", "Serviço de Integração", "valor", "1250.00"),
                Map.of("codigo", "SKU-02", "descricao", "Suporte Técnico", "valor", "650.00")
        ));
        data.put("lista", buildTextLista());

        return new TemplateExampleGuide(
                TemplateType.XML,
                "FreeMarker (XML auto-escape)",
                "exemplo-template.xml",
                TemplateType.XML.getMediaType(),
                "Template XML para integrações estruturadas com auto-escape válido "
                        + "(formato de dados: não utiliza imagens nem quebra de página).",
                List.of(
                        new SyntaxRule("${variavel}", "Interpolação com auto-escape XML válido."),
                        new SyntaxRule("<#list itens as item>...</#list>",
                                "Geração dinâmica de nós XML repetidos."),
                        new SyntaxRule("charset / lineEnding",
                                "Suporte a UTF_8, ISO_8859_1, WINDOWS_1252 e LF/CRLF.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildCsvGuide() {
        String sample = """
                codigo;produto;categoria;valor
                <#list itens as item>${item.codigo};${item.produto};${item.categoria};${item.valor}
                </#list>""";

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("itens", List.of(
                Map.of("codigo", "SKU-01", "produto", "Notebook Pro", "categoria", "Hardware", "valor", "5500.00"),
                Map.of("codigo", "SKU-02", "produto", "Monitor 4K", "categoria", "Periféricos", "valor", "1800.00")
        ));

        return new TemplateExampleGuide(
                TemplateType.CSV,
                "FreeMarker (PlainText + Encoding/CRLF configurável)",
                "exemplo-template.csv",
                TemplateType.CSV.getMediaType(),
                "Template CSV tabular com encoding e quebra de linha configuráveis "
                        + "(formato tabular plano: não utiliza imagens nem quebra de página).",
                List.of(
                        new SyntaxRule("<#list itens as item>...</#list>",
                                "Gera uma linha por registro preservando o separador definido (; ou ,)."),
                        new SyntaxRule("charset / lineEnding",
                                "Use charset=UTF_8_BOM e lineEnding=CRLF para compatibilidade total com Excel.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildTxtGuide() {
        String sample = """
                ==================================================
                                ${titulo}
                ==================================================

                ${textoCentral}

                Cliente: ${cliente}
                <#if vip?? && vip?is_boolean && vip>Categoria: CLIENTE VIP
                </#if>
                Itens:
                <#list itens as item>- ${item.descricao}: ${item.valor}
                </#list>

                Observações:
                <#list lista as trecho>
                --------------------------------------------------
                ${trecho.titulo}
                ${trecho.texto}
                </#list>""";

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("titulo", "RELATÓRIO DE ATENDIMENTO");
        data.put("textoCentral", "Documento textual emitido automaticamente pelo sistema.");
        data.put("cliente", "João da Silva");
        data.put("vip", true);
        data.put("itens", List.of(
                Map.of("descricao", "Atendimento Inicial", "valor", "R$ 200,00"),
                Map.of("descricao", "Revisão Final", "valor", "R$ 150,00")
        ));
        data.put("lista", buildTextLista());

        return new TemplateExampleGuide(
                TemplateType.TXT,
                "FreeMarker (PlainText + Encoding/CRLF configurável)",
                "exemplo-template.txt",
                TemplateType.TXT.getMediaType(),
                "Template texto puro (.txt) para relatórios simples e arquivos posicionais "
                        + "(formato textual puro: não utiliza imagens nem quebra de página).",
                List.of(
                        new SyntaxRule("${variavel}", "Substituição direta em texto puro."),
                        new SyntaxRule("<#list itens as item> / <#if condicao>",
                                "Repetição de linhas/blocos e exibição condicional."),
                        new SyntaxRule("charset / lineEnding",
                                "Suporte a ISO_8859_1, WINDOWS_1252, UTF_8_BOM e CRLF para sistemas legados.")
                ),
                sample,
                data
        );
    }
}
