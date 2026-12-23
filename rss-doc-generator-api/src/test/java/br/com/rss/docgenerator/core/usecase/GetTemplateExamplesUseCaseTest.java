package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import br.com.rss.docgenerator.adapters.out.engine.FreeMarkerTextTemplateEngineAdapter;
import br.com.rss.docgenerator.adapters.out.engine.JxlsExcelTemplateEngineAdapter;
import br.com.rss.docgenerator.adapters.out.engine.OpenDocumentTemplateEngineAdapter;
import br.com.rss.docgenerator.adapters.out.engine.PoiTlWordTemplateEngineAdapter;
import br.com.rss.docgenerator.adapters.out.engine.TemplateSampleGeneratorAdapter;
import br.com.rss.docgenerator.core.domain.TemplateExampleFile;
import br.com.rss.docgenerator.core.domain.TemplateExampleGuide;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.validator.TemplateFileValidator;
import br.com.rss.docgenerator.core.validator.TemplateFileValidator.TemplateFileValidationContext;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.junit.jupiter.api.Test;

class GetTemplateExamplesUseCaseTest {

    private final TemplateSampleGeneratorAdapter sampleGenerator = new TemplateSampleGeneratorAdapter();
    private final GetTemplateExamplesUseCase useCase = new GetTemplateExamplesUseCase(sampleGenerator);
    private final TemplateFileValidator fileValidator = new TemplateFileValidator();
    private final PoiTlWordTemplateEngineAdapter wordEngine = new PoiTlWordTemplateEngineAdapter();
    private final JxlsExcelTemplateEngineAdapter excelEngine = new JxlsExcelTemplateEngineAdapter();
    private final FreeMarkerTextTemplateEngineAdapter textEngine = new FreeMarkerTextTemplateEngineAdapter();
    private final OpenDocumentTemplateEngineAdapter openDocumentEngine =
            new OpenDocumentTemplateEngineAdapter(textEngine);

    @Test
    @SuppressWarnings("unchecked")
    void shouldReturnGuidesMatchingRealCapabilitiesForAllEightSupportedTemplateTypes() {
        List<TemplateExampleGuide> guides = useCase.findAll();

        assertThat(guides).extracting(TemplateExampleGuide::type)
                .containsExactly(
                        TemplateType.DOCX,
                        TemplateType.ODT,
                        TemplateType.XLSX,
                        TemplateType.ODS,
                        TemplateType.HTML,
                        TemplateType.XML,
                        TemplateType.CSV,
                        TemplateType.TXT
                );

        for (TemplateExampleGuide guide : guides) {
            TemplateType type = guide.type();
            assertThat(guide.engine()).isNotBlank();
            assertThat(guide.fileName()).endsWith("." + type.getExtension());
            assertThat(guide.syntaxRules()).isNotEmpty();

            Map<String, Object> sampleData = guide.sampleData();
            assertThat(sampleData).doesNotContainKey("listaPaginas");
            assertThat((List<?>) sampleData.get("itens")).isNotEmpty();

            if (type.supportsImages()) {
                assertThat(sampleData).containsKeys("logo", "titulo", "textoCentral", "lista");
                List<Map<String, Object>> lista = (List<Map<String, Object>>) sampleData.get("lista");
                assertThat(lista).hasSize(2);
                for (Map<String, Object> entry : lista) {
                    assertThat(entry).containsKeys("logo", "titulo", "texto");
                }
            } else {
                assertThat(sampleData).doesNotContainKey("logo");
                if (sampleData.containsKey("lista")) {
                    List<Map<String, Object>> lista = (List<Map<String, Object>>) sampleData.get("lista");
                    assertThat(lista).hasSize(2);
                    for (Map<String, Object> entry : lista) {
                        assertThat(entry).containsKeys("titulo", "texto").doesNotContainKey("logo");
                    }
                }
            }
        }
    }

    @Test
    void shouldGenerateValidDownloadableSampleFilesThatExtractAndRenderDirectlyWithSampleData() throws Exception {
        for (TemplateType type : TemplateType.values()) {
            TemplateExampleGuide guide = useCase.findByType(type);
            TemplateExampleFile file = useCase.downloadByType(type);

            assertThat(file.content()).isNotEmpty();
            assertThatCode(() -> fileValidator.validate(
                    new TemplateFileValidationContext(file.fileName(), file.content())))
                    .doesNotThrowAnyException();

            List<TemplateVariable> extracted = switch (type) {
                case DOCX -> wordEngine.extractVariables(file.content());
                case XLSX -> excelEngine.extractVariables(file.content());
                case ODT, ODS -> openDocumentEngine.extractVariables(type, file.content());
                case HTML, XML, CSV, TXT -> textEngine.extractVariables(type, file.content());
            };
            assertThat(extracted)
                    .as("Variáveis extraídas para o exemplo %s", type)
                    .isNotEmpty();
            assertThat(extracted)
                    .extracting(TemplateVariable::name)
                    .doesNotContain("PAGE_BREAK", "listaPaginas");

            byte[] rendered = switch (type) {
                case DOCX -> wordEngine.render(file.content(), guide.sampleData());
                case XLSX -> excelEngine.render(file.content(), guide.sampleData());
                case ODT, ODS -> openDocumentEngine.render(type, file.content(), guide.sampleData());
                case HTML, XML, CSV, TXT -> textEngine.render(type, file.content(), guide.sampleData());
            };
            assertThat(rendered)
                    .as("Documento renderizado diretamente com sampleData para %s", type)
                    .isNotEmpty();

            if (type == TemplateType.DOCX) {
                try (XWPFDocument renderedDoc = new XWPFDocument(new ByteArrayInputStream(rendered))) {
                    assertThat(renderedDoc.getTables()).hasSize(1);
                    XWPFTable renderedTable = renderedDoc.getTables().getFirst();
                    // 1 linha de cabeçalho + 2 linhas de dados (sem linha em branco)
                    assertThat(renderedTable.getNumberOfRows()).isEqualTo(3);
                    assertThat(renderedTable.getRow(0).getCell(0).getText()).isEqualTo("Produto");
                    assertThat(renderedTable.getRow(1).getCell(0).getText()).isEqualTo("Consultoria Técnica");
                    assertThat(renderedTable.getRow(2).getCell(0).getText()).isEqualTo("Suporte Mensal");

                    long pageBreaks = renderedDoc.getParagraphs().stream()
                            .flatMap(p -> p.getRuns().stream())
                            .mapToLong(r -> r.getCTR().sizeOfBrArray())
                            .sum();
                    assertThat(pageBreaks).isEqualTo(2);
                    assertThat(renderedDoc.getParagraphs())
                            .noneMatch(p -> p.getText().contains("[[PAGE_BREAK]]"));
                }
            }

            if (type == TemplateType.HTML) {
                String html = new String(rendered, StandardCharsets.UTF_8);
                assertThat(html).contains("page-break-before: always; break-before: page;");
                assertThat(html).doesNotContain("[[PAGE_BREAK]]");
            }

            if (type == TemplateType.CSV) {
                String csv = new String(rendered, StandardCharsets.UTF_8);
                List<String> lines = csv.lines().filter(l -> !l.isBlank()).toList();
                assertThat(lines).hasSize(3);
                for (String line : lines) {
                    assertThat(line.split(";")).hasSize(4);
                }
                assertThat(csv).doesNotContain("data:image");
            }
        }
    }

    @Test
    void shouldRenderTxtGuideWhenVipIsAString() {
        TemplateExampleGuide guide = useCase.findByType(TemplateType.TXT);
        TemplateExampleFile file = useCase.downloadByType(TemplateType.TXT);
        Map<String, Object> data = new HashMap<>(guide.sampleData());
        data.put("vip", "Exemplo vip");

        byte[] rendered = textEngine.render(TemplateType.TXT, file.content(), data);
        String text = new String(rendered, StandardCharsets.UTF_8);

        assertThat(text).contains("Cliente: João da Silva");
        assertThat(text).doesNotContain("Categoria: CLIENTE VIP");
        assertThat(text).doesNotContain("data:image");
    }
}
