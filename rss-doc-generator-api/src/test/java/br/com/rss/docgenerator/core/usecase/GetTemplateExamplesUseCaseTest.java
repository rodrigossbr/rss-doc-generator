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
    void shouldReturnGuidesForAllNineSupportedTemplateTypesWithListaAndListaPaginas() {
        List<TemplateExampleGuide> guides = useCase.findAll();

        assertThat(guides).extracting(TemplateExampleGuide::type)
                .containsExactly(
                        TemplateType.DOCX,
                        TemplateType.ODT,
                        TemplateType.XLSX,
                        TemplateType.ODS,
                        TemplateType.HTML,
                        TemplateType.XML,
                        TemplateType.JSON,
                        TemplateType.CSV,
                        TemplateType.TXT
                );

        for (TemplateExampleGuide guide : guides) {
            assertThat(guide.engine()).isNotBlank();
            assertThat(guide.fileName()).endsWith("." + guide.type().getExtension());
            assertThat(guide.syntaxRules()).isNotEmpty();

            Map<String, Object> sampleData = guide.sampleData();
            assertThat(sampleData).containsKeys("logo", "titulo", "textoCentral", "itens", "lista", "listaPaginas");
            assertThat((List<?>) sampleData.get("itens")).isNotEmpty();

            List<Map<String, Object>> lista = (List<Map<String, Object>>) sampleData.get("lista");
            assertThat(lista).as("Lista sequencial não vazia em %s", guide.type()).isNotEmpty();
            for (Map<String, Object> entry : lista) {
                assertThat(entry).containsKeys("logo", "titulo", "texto");
            }

            List<Map<String, Object>> listaPaginas = (List<Map<String, Object>>) sampleData.get("listaPaginas");
            assertThat(listaPaginas).as("Lista de páginas não vazia em %s", guide.type()).isNotEmpty();
            for (Map<String, Object> entry : listaPaginas) {
                assertThat(entry).containsKeys("logo", "titulo", "texto");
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
                case HTML, XML, JSON, CSV, TXT -> textEngine.extractVariables(type, file.content());
            };
            assertThat(extracted)
                    .as("Variáveis extraídas para o exemplo %s", type)
                    .isNotEmpty();

            byte[] rendered = switch (type) {
                case DOCX -> wordEngine.render(file.content(), guide.sampleData());
                case XLSX -> excelEngine.render(file.content(), guide.sampleData());
                case ODT, ODS -> openDocumentEngine.render(type, file.content(), guide.sampleData());
                case HTML, XML, JSON, CSV, TXT -> textEngine.render(type, file.content(), guide.sampleData());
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
                }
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
    }
}
