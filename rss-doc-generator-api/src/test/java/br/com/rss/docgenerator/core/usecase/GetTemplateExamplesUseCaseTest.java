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
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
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
    void shouldReturnGuidesForAllNineSupportedTemplateTypes() {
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
            assertThat(guide.sampleData()).isNotEmpty();
        }
    }

    @Test
    void shouldGenerateValidDownloadableSampleFilesThatExtractAndRenderSuccessfully() throws Exception {
        String realPngDataUri = "data:image/png;base64," + createSamplePngBase64();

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
                case DOCX -> {
                    Map<String, Object> docxData = new LinkedHashMap<>(guide.sampleData());
                    docxData.put("logo", realPngDataUri);
                    docxData.put("paginas", List.of(
                            Map.of("titulo", "Anexo 1", "foto", realPngDataUri)
                    ));
                    yield wordEngine.render(file.content(), docxData);
                }
                case XLSX -> excelEngine.render(file.content(), guide.sampleData());
                case ODT, ODS -> openDocumentEngine.render(type, file.content(), guide.sampleData());
                case HTML, XML, JSON, CSV, TXT -> textEngine.render(type, file.content(), guide.sampleData());
            };
            assertThat(rendered)
                    .as("Documento renderizado para o exemplo %s", type)
                    .isNotEmpty();
        }
    }

    private String createSamplePngBase64() throws Exception {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect(0, 0, 10, 10);
        g2d.dispose();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        }
    }
}
