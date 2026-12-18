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
            case JSON -> buildJsonGuide();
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

    private List<Map<String, Object>> buildDefaultLista() {
        Map<String, Object> item1 = new LinkedHashMap<>();
        item1.put("logo", SAMPLE_LOGO_DATA_URI);
        item1.put("titulo", "Trecho 1 - Sequencial");
        item1.put("texto", "Texto centralizado exibido logo abaixo do conteúdo principal.");

        Map<String, Object> item2 = new LinkedHashMap<>();
        item2.put("logo", SAMPLE_LOGO_DATA_URI);
        item2.put("titulo", "Trecho 2 - Sequencial");
        item2.put("texto", "Segundo trecho exibido imediatamente abaixo do anterior.");

        return List.of(item1, item2);
    }

    private List<Map<String, Object>> buildDefaultListaPaginas() {
        Map<String, Object> pag1 = new LinkedHashMap<>();
        pag1.put("logo", SAMPLE_LOGO_DATA_URI);
        pag1.put("titulo", "Página Anexa 1 - Comprovante");
        pag1.put("texto", "Conteúdo centralizado renderizado em sua própria página.");

        Map<String, Object> pag2 = new LinkedHashMap<>();
        pag2.put("logo", SAMPLE_LOGO_DATA_URI);
        pag2.put("titulo", "Página Anexa 2 - Termo Final");
        pag2.put("texto", "Segunda página independente com logo, título e texto no centro.");

        return List.of(pag1, pag2);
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
        data.put("lista", buildDefaultLista());
        data.put("listaPaginas", buildDefaultListaPaginas());

        return new TemplateExampleGuide(
                TemplateType.DOCX,
                "POI-TL + Gotenberg (PDF / PDF/A / PDF/UA)",
                "exemplo-template.docx",
                TemplateType.DOCX.getMediaType(),
                "Template Word (.docx) com cabeçalho centralizado, tabela de itens, lista sequencial "
                        + "('lista' — um abaixo do outro) e lista paginada ('listaPaginas' — um por página).",
                List.of(
                        new SyntaxRule("{{campo}} / {{@logo}}",
                                "Texto simples e imagem Base64 (Data URI ou objeto {base64, width, height})."),
                        new SyntaxRule("{{itens}} + [campo]",
                                "Em tabela: coloque {{itens}} na própria linha do cabeçalho (ex.: Produto{{itens}}) "
                                        + "e [campo] na linha abaixo, evitando linhas em branco."),
                        new SyntaxRule("{{?lista}}...{{/lista}} (Lista simples)",
                                "Não coloque quebra de página dentro do bloco: cada elemento do array é "
                                        + "renderizado um abaixo do outro."),
                        new SyntaxRule("{{?listaPaginas}}...{{/listaPaginas}} (Lista por páginas)",
                                "Insira uma Quebra de Página (Ctrl+Enter no Word) no início do bloco: "
                                        + "cada elemento do array gera uma nova página.")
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
        data.put("lista", buildDefaultLista());
        data.put("listaPaginas", buildDefaultListaPaginas());

        return new TemplateExampleGuide(
                TemplateType.ODT,
                "OpenDocument (ISO/IEC 26300) + FreeMarker XML + Gotenberg",
                "exemplo-template.odt",
                TemplateType.ODT.getMediaType(),
                "Template OpenDocument Text (.odt — LibreOffice Writer) com cabeçalho, itens, lista sequencial "
                        + "('lista') e lista com quebra de página nativa ('listaPaginas' via fo:break-before=\"page\").",
                List.of(
                        new SyntaxRule("${variavel} / ${@logo}",
                                "Texto com auto-escape XML e imagem Base64 (aceita Data URI ou objeto {base64})."),
                        new SyntaxRule("[#list lista as trecho]...[/#list] (Lista simples)",
                                "Sintaxe XML-válida (abre e edita no LibreOffice Writer sem erro): um abaixo do outro."),
                        new SyntaxRule("[#list listaPaginas as pagina]...[/#list] (Lista por páginas)",
                                "Aplique Quebra de Página (Ctrl+Enter no LibreOffice) no primeiro parágrafo do bloco.")
                ),
                null,
                data
        );
    }

    private TemplateExampleGuide buildXlsxGuide() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Relatório Financeiro Consolidado");
        data.put("textoCentral", "Demonstrativo centralizado dos itens faturados no período.");
        data.put("empresa", "RSS Tech");
        data.put("itens", List.of(
                Map.of("produto", "Notebook Pro", "valor", 5500),
                Map.of("produto", "Monitor 4K", "valor", 1800)
        ));
        data.put("lista", buildDefaultLista());
        data.put("listaPaginas", buildDefaultListaPaginas());

        return new TemplateExampleGuide(
                TemplateType.XLSX,
                "JXLS + Gotenberg (PDF / PDF/A / PDF/UA)",
                "exemplo-template.xlsx",
                TemplateType.XLSX.getMediaType(),
                "Template Excel (.xlsx) com logo embutida, título e texto centralizados, tabela de itens, "
                        + "seção 'lista' (um abaixo do outro) e seção 'listaPaginas' (compatível com multisheet).",
                List.of(
                        new SyntaxRule("jx:area(lastCell=\"C13\")",
                                "Comentário obrigatório na célula inicial (A1) delimitando toda a área do template."),
                        new SyntaxRule("jx:each(items=\"lista\" var=\"trecho\" lastCell=\"C11\")",
                                "Renderiza a lista de trechos um abaixo do outro."),
                        new SyntaxRule("jx:each(items=\"listaPaginas\" var=\"pagina\" lastCell=\"C13\")",
                                "Lista de páginas (adicione multisheet=\"sheetNames\" para 1 aba/página por item).")
                ),
                null,
                data
        );
    }

    private TemplateExampleGuide buildOdsGuide() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Balancete Orçamentário 2026");
        data.put("textoCentral", "Resumo centralizado das rubricas executadas no exercício.");
        data.put("orgao", "Controladoria Geral");
        data.put("exercicio", "2026");
        data.put("itens", List.of(
                Map.of("rubrica", "3390.30 - Material de Consumo", "valor", "R$ 45.000,00"),
                Map.of("rubrica", "3390.39 - Serviços de Terceiros", "valor", "R$ 120.000,00")
        ));
        data.put("lista", buildDefaultLista());
        data.put("listaPaginas", buildDefaultListaPaginas());

        return new TemplateExampleGuide(
                TemplateType.ODS,
                "OpenDocument (ISO/IEC 26300) + FreeMarker XML + Gotenberg",
                "exemplo-template.ods",
                TemplateType.ODS.getMediaType(),
                "Template OpenDocument Spreadsheet (.ods) com 'lista' na planilha principal e 'listaPaginas' "
                        + "gerando uma aba (<table:table>) separada por item (uma página por item no PDF).",
                List.of(
                        new SyntaxRule("[#list lista as trecho]...[/#list]",
                                "Sintaxe XML-válida (abre no LibreOffice Calc sem erro): repete linhas dinamicamente."),
                        new SyntaxRule("${@logo} / ${trecho.titulo} / ${trecho.texto}",
                                "Imagem Base64 e células de texto com auto-escape XML válido.")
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
                    header, .trecho, .pagina { text-align: center; }
                    header img, .trecho img, .pagina img { width: 64px; height: 64px; }
                    .trecho { padding: 20px 16px; margin-top: 16px; border-top: 1px solid #e0e0e0; }
                    .pagina {
                      padding: 32px 16px;
                      page-break-before: always;
                      break-before: page;
                    }
                  </style>
                </head>
                <body>
                  <#-- GUIA RÁPIDO: variáveis FreeMarker têm auto-escape HTML automático contra XSS -->
                  <p class="hint">1. Cabeçalho — logo em Base64, título e texto centralizados:</p>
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

                  <#-- 3. Lista simples: renderiza um elemento abaixo do outro na mesma página -->
                  <p class="hint">3. Lista simples ('lista') — COMO USAR: bloco sem quebra de página
                    (itens aparecem um abaixo do outro):</p>
                  <#list lista as trecho>
                  <section class="trecho">
                    <img src="${trecho.logo}" alt="Logo" />
                    <h2>${trecho.titulo}</h2>
                    <p>${trecho.texto}</p>
                  </section>
                  </#list>

                  <#-- 4. Lista por páginas: classe .pagina aplica break-before: page (1 item por página no PDF) -->
                  <#list listaPaginas as pagina>
                  <section class="pagina">
                    <p class="hint">4. Lista por páginas ('listaPaginas') — COMO USAR: CSS page-break-before: always
                      faz cada elemento iniciar em uma nova página no PDF:</p>
                    <img src="${pagina.logo}" alt="Logo" />
                    <h2>${pagina.titulo}</h2>
                    <p>${pagina.texto}</p>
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
        data.put("lista", buildDefaultLista());
        data.put("listaPaginas", buildDefaultListaPaginas());

        return new TemplateExampleGuide(
                TemplateType.HTML,
                "FreeMarker (HTML auto-escape) + Gotenberg Chromium (PDF / PDF/A / PDF/UA)",
                "exemplo-template.html",
                TemplateType.HTML.getMediaType(),
                "Template HTML com cabeçalho centralizado, itens, 'lista' (um abaixo do outro) e "
                        + "'listaPaginas' (um por página em PDF via page-break-before: always).",
                List.of(
                        new SyntaxRule("<#list lista as trecho>...</#list>",
                                "Renderiza seções centralizadas uma abaixo da outra."),
                        new SyntaxRule("<#list listaPaginas as pagina>...</#list>",
                                "Renderiza uma seção por página ao converter para PDF/PDF-A (break-before: page)."),
                        new SyntaxRule("${variavel}", "Interpolação segura com auto-escape HTML.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildXmlGuide() {
        String sample = """
                <?xml version="1.0" encoding="UTF-8"?>
                <!-- GUIA RÁPIDO (XML): variáveis têm auto-escape automático (&, <, >) e listas repetem nós XML -->
                <documento id="${numero}">
                  <!-- 1. Cabeçalho: logo em Base64, título e texto central -->
                  <cabecalho>
                    <logo>${logo}</logo>
                    <titulo>${titulo}</titulo>
                    <textoCentral>${textoCentral}</textoCentral>
                  </cabecalho>
                  <cliente>${cliente}</cliente>
                  <!-- 2. Itens principais: gera um nó <item> por registro de 'itens' -->
                  <itens>
                  <#list itens as item>
                    <item codigo="${item.codigo}">
                      <descricao>${item.descricao}</descricao>
                      <valor>${item.valor}</valor>
                    </item>
                  </#list>
                  </itens>
                  <!-- 3. Lista sequencial ('lista'): trechos em sequência -->
                  <lista>
                  <#list lista as trecho>
                    <trecho>
                      <logo>${trecho.logo}</logo>
                      <titulo>${trecho.titulo}</titulo>
                      <texto>${trecho.texto}</texto>
                    </trecho>
                  </#list>
                  </lista>
                  <!-- 4. Lista paginada ('listaPaginas'): trechos agrupados por página -->
                  <listaPaginas>
                  <#list listaPaginas as pagina>
                    <pagina>
                      <logo>${pagina.logo}</logo>
                      <titulo>${pagina.titulo}</titulo>
                      <texto>${pagina.texto}</texto>
                    </pagina>
                  </#list>
                  </listaPaginas>
                </documento>
                """;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("numero", "PED-2026-01");
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Pedido Eletrônico de Serviços");
        data.put("textoCentral", "Documento XML estruturado gerado automaticamente.");
        data.put("cliente", "ACME & Associados");
        data.put("itens", List.of(
                Map.of("codigo", "SKU-01", "descricao", "Serviço de Integração", "valor", "1250.00"),
                Map.of("codigo", "SKU-02", "descricao", "Suporte Técnico", "valor", "650.00")
        ));
        data.put("lista", buildDefaultLista());
        data.put("listaPaginas", buildDefaultListaPaginas());

        return new TemplateExampleGuide(
                TemplateType.XML,
                "FreeMarker (XML auto-escape)",
                "exemplo-template.xml",
                TemplateType.XML.getMediaType(),
                "Template XML com cabeçalho, itens, 'lista' e 'listaPaginas' (logo, título e texto).",
                List.of(
                        new SyntaxRule("${variavel}", "Interpolação com auto-escape XML válido."),
                        new SyntaxRule("<#list lista as trecho> / <#list listaPaginas as pagina>",
                                "Geração dinâmica de nós XML repetidos.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildJsonGuide() {
        String sample = """
                {
                  "guia": "Strings usam ?json_string para escapar aspas; arrays repetem itens com vírgula automática.",
                  "logo": "${logo?json_string}",
                  "titulo": "${titulo?json_string}",
                  "textoCentral": "${textoCentral?json_string}",
                  "orgao": "${orgao?json_string}",
                  "exercicio": ${exercicio},
                  "itens": [
                    <#list itens as item>
                    {
                      "codigo": "${item.codigo?json_string}",
                      "descricao": "${item.descricao?json_string}",
                      "valor": ${item.valor}
                    }<#sep>,
                    </#list>
                  ],
                  "lista": [
                    <#list lista as trecho>
                    {
                      "logo": "${trecho.logo?json_string}",
                      "titulo": "${trecho.titulo?json_string}",
                      "texto": "${trecho.texto?json_string}"
                    }<#sep>,
                    </#list>
                  ],
                  "listaPaginas": [
                    <#list listaPaginas as pagina>
                    {
                      "logo": "${pagina.logo?json_string}",
                      "titulo": "${pagina.titulo?json_string}",
                      "texto": "${pagina.texto?json_string}"
                    }<#sep>,
                    </#list>
                  ]
                }
                """;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Relatório de Dados Abertos");
        data.put("textoCentral", "Extrato consolidado das despesas públicas do exercício.");
        data.put("orgao", "Portal de Dados Abertos");
        data.put("exercicio", 2026);
        data.put("itens", List.of(
                Map.of("codigo", "DESP-001", "descricao", "Educação Básica", "valor", 150000),
                Map.of("codigo", "DESP-002", "descricao", "Saúde Preventiva", "valor", 210000)
        ));
        data.put("lista", buildDefaultLista());
        data.put("listaPaginas", buildDefaultListaPaginas());

        return new TemplateExampleGuide(
                TemplateType.JSON,
                "FreeMarker + Validação Jackson JSON",
                "exemplo-template.json",
                TemplateType.JSON.getMediaType(),
                "Template JSON com cabeçalho, itens, 'lista' e 'listaPaginas' (validação Jackson na saída).",
                List.of(
                        new SyntaxRule("${campo?json_string}",
                                "Escapa aspas e quebras de linha com segurança dentro de strings JSON."),
                        new SyntaxRule("<#list lista as trecho> / <#list listaPaginas as pagina>",
                                "Itera arrays JSON inserindo vírgulas automaticamente com <#sep>,.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildCsvGuide() {
        String sample = """
                codigo;produto;valor
                <#list itens as item>${item.codigo};${item.produto};${item.valor}
                </#list>
                tipo;logo;titulo;texto
                <#list lista as trecho>LISTA;${trecho.logo};${trecho.titulo};${trecho.texto}
                </#list><#list listaPaginas as pagina>PAGINA;${pagina.logo};${pagina.titulo};${pagina.texto}
                </#list>""";

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "Catálogo de Produtos");
        data.put("textoCentral", "Exportação oficial de itens cadastrados.");
        data.put("itens", List.of(
                Map.of("codigo", "SKU-01", "produto", "Notebook Pro", "valor", "5500.00"),
                Map.of("codigo", "SKU-02", "produto", "Monitor 4K", "valor", "1800.00")
        ));
        data.put("lista", buildDefaultLista());
        data.put("listaPaginas", buildDefaultListaPaginas());

        return new TemplateExampleGuide(
                TemplateType.CSV,
                "FreeMarker (PlainText + Encoding/CRLF configurável)",
                "exemplo-template.csv",
                TemplateType.CSV.getMediaType(),
                "Template CSV com tabela de itens, 'lista' e 'listaPaginas' (UTF-8 BOM / ISO-8859-1 / CRLF).",
                List.of(
                        new SyntaxRule("<#list lista as trecho> / <#list listaPaginas as pagina>",
                                "Gera uma linha por elemento mantendo o separador definido (; ou ,)."),
                        new SyntaxRule("charset / lineEnding",
                                "Use charset=UTF_8_BOM e lineEnding=CRLF para compatibilidade total com Excel.")
                ),
                sample,
                data
        );
    }

    private TemplateExampleGuide buildTxtGuide() {
        String sample = """
                [GUIA RÁPIDO (TXT): variáveis são substituídas em texto puro; listas repetem linhas/blocos.]

                [1. CABEÇALHO — logo, título e texto central]
                ==================================================
                Logo: ${logo}
                                ${titulo}
                ==================================================

                ${textoCentral}

                [2. DADOS, BLOCO CONDICIONAL E LISTA DE ITENS]
                Cliente: ${cliente}
                <#if vip?? && vip?is_boolean && vip>Categoria: CLIENTE VIP
                </#if>
                Itens:
                <#list itens as item>- ${item.descricao}: ${item.valor}
                </#list>

                [3. LISTA SEQUENCIAL ('lista') — um trecho abaixo do outro]
                <#list lista as trecho>
                --------------------------------------------------
                Logo: ${trecho.logo}
                                ${trecho.titulo}
                ${trecho.texto}
                </#list>

                [4. LISTA PAGINADA ('listaPaginas') — um bloco por página]
                <#list listaPaginas as pagina>
                ==================== NOVA PÁGINA ====================
                Logo: ${pagina.logo}
                                ${pagina.titulo}
                ${pagina.texto}
                </#list>""";

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", SAMPLE_LOGO_DATA_URI);
        data.put("titulo", "RELATÓRIO DE ATENDIMENTO");
        data.put("textoCentral", "Documento textual emitido automaticamente pelo sistema.");
        data.put("cliente", "João da Silva");
        data.put("vip", true);
        data.put("itens", List.of(
                Map.of("descricao", "Atendimento Inicial", "valor", "R$ 200,00"),
                Map.of("descricao", "Revisão Final", "valor", "R$ 150,00")
        ));
        data.put("lista", buildDefaultLista());
        data.put("listaPaginas", buildDefaultListaPaginas());

        return new TemplateExampleGuide(
                TemplateType.TXT,
                "FreeMarker (PlainText + Encoding/CRLF configurável)",
                "exemplo-template.txt",
                TemplateType.TXT.getMediaType(),
                "Template texto puro (.txt) com cabeçalho, itens, 'lista' (um abaixo do outro) e "
                        + "'listaPaginas' (separado por bloco de página).",
                List.of(
                        new SyntaxRule("${variavel}", "Substituição direta em texto puro."),
                        new SyntaxRule("<#list lista as trecho> / <#list listaPaginas as pagina>",
                                "Repetição sequencial e blocos com separador de página."),
                        new SyntaxRule("charset / lineEnding",
                                "Suporte a ISO_8859_1, WINDOWS_1252, UTF_8_BOM e CRLF para sistemas legados.")
                ),
                sample,
                data
        );
    }
}
