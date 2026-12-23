package br.com.rss.docgenerator.adapters.out.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.junit.jupiter.api.Test;

class PoiTlWordTemplateEngineAdapterTest {

    private final PoiTlWordTemplateEngineAdapter adapter = new PoiTlWordTemplateEngineAdapter();

    @Test
    void shouldRenderWordTemplatePlaceholders() throws Exception {
        byte[] templateBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.createParagraph().createRun().setText("Olá {{cliente}}, contrato {{numero}}");
            doc.write(out);
            templateBytes = out.toByteArray();
        }

        byte[] renderedBytes = adapter.render(
                templateBytes,
                Map.of("cliente", "Rodrigo", "numero", "2026-001"));

        try (XWPFDocument result = new XWPFDocument(new ByteArrayInputStream(renderedBytes))) {
            assertThat(result.getParagraphs()).hasSize(1);
            assertThat(result.getParagraphs().getFirst().getText())
                    .isEqualTo("Olá Rodrigo, contrato 2026-001");
        }
    }

    @Test
    void shouldRenderBase64ImagesAsDataUriAndObject() throws Exception {
        byte[] templateBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.createParagraph().createRun().setText("Logo: {{@logo}}");
            doc.createParagraph().createRun().setText("Assinatura: {{@assinatura}}");
            doc.write(out);
            templateBytes = out.toByteArray();
        }

        String logoBase64 = createSamplePngBase64(Color.BLUE);
        String assinaturaBase64 = createSamplePngBase64(Color.RED);
        String dataUri = "data:image/png;base64," + logoBase64;

        byte[] renderedBytes = adapter.render(
                templateBytes,
                Map.of(
                        "logo", dataUri,
                        "assinatura", Map.of("base64", assinaturaBase64, "width", 80, "height", 40)
                ));

        try (XWPFDocument result = new XWPFDocument(new ByteArrayInputStream(renderedBytes))) {
            assertThat(result.getAllPictures()).hasSize(2);
            long embeddedCount = result.getParagraphs().stream()
                    .flatMap(p -> p.getRuns().stream())
                    .mapToLong(r -> r.getEmbeddedPictures().size())
                    .sum();
            assertThat(embeddedCount).isEqualTo(2);
        }
    }

    @Test
    void shouldRenderDynamicMultiPageSectionWithBase64Images() throws Exception {
        byte[] templateBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.createParagraph().createRun().setText("{{?paginas}}");
            doc.createParagraph().createRun().setText("Página: {{titulo}}");
            doc.createParagraph().createRun().setText("{{@foto}}");
            XWPFParagraph breakParagraph = doc.createParagraph();
            XWPFRun breakRun = breakParagraph.createRun();
            breakRun.addBreak(BreakType.PAGE);
            doc.createParagraph().createRun().setText("{{/paginas}}");
            doc.write(out);
            templateBytes = out.toByteArray();
        }

        List<Map<String, Object>> paginas = List.of(
                Map.of("titulo", "Anexo 1", "foto", "data:image/png;base64," + createSamplePngBase64(Color.BLUE)),
                Map.of("titulo", "Anexo 2", "foto", "data:image/png;base64," + createSamplePngBase64(Color.RED)),
                Map.of("titulo", "Anexo 3", "foto", "data:image/png;base64," + createSamplePngBase64(Color.GREEN))
        );

        byte[] renderedBytes = adapter.render(templateBytes, Map.of("paginas", paginas));

        try (XWPFDocument result = new XWPFDocument(new ByteArrayInputStream(renderedBytes))) {
            List<String> texts = result.getParagraphs().stream()
                    .map(XWPFParagraph::getText)
                    .filter(text -> !text.isBlank())
                    .toList();

            assertThat(texts).containsExactly("Página: Anexo 1", "Página: Anexo 2", "Página: Anexo 3");
            assertThat(result.getAllPictures()).hasSize(3);
            long embeddedCount = result.getParagraphs().stream()
                    .flatMap(p -> p.getRuns().stream())
                    .mapToLong(r -> r.getEmbeddedPictures().size())
                    .sum();
            assertThat(embeddedCount).isEqualTo(3);
        }
    }

    @Test
    void shouldReplacePageBreakMarkerInStandaloneAndInlineParagraphs() throws Exception {
        byte[] templateBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.createParagraph().createRun().setText("Capa: {{titulo}}");
            XWPFParagraph splitMarker = doc.createParagraph();
            splitMarker.createRun().setText("[[PAGE_");
            splitMarker.createRun().setText("BREAK]]");
            doc.createParagraph().createRun().setText("Antes [[PAGE_BREAK]] Depois");
            doc.write(out);
            templateBytes = out.toByteArray();
        }

        assertThat(adapter.extractVariables(templateBytes))
                .extracting(TemplateVariable::name)
                .containsExactly("titulo");

        byte[] renderedBytes = adapter.render(templateBytes, Map.of("titulo", "Relatório"));

        try (XWPFDocument result = new XWPFDocument(new ByteArrayInputStream(renderedBytes))) {
            long breaks = result.getParagraphs().stream()
                    .flatMap(p -> p.getRuns().stream())
                    .mapToLong(r -> r.getCTR().sizeOfBrArray())
                    .sum();
            assertThat(breaks).isEqualTo(2);
            assertThat(result.getParagraphs())
                    .noneMatch(p -> p.getText().contains("[[PAGE_BREAK]]"));
            assertThat(result.getParagraphs().get(2).getText()).contains("Antes").contains("Depois");
        }
    }

    @Test
    void shouldRenderDynamicTableRowsWithLoopPolicy() throws Exception {
        byte[] templateBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XWPFTable table = doc.createTable(3, 2);
            table.getRow(0).getCell(0).setText("Produto");
            table.getRow(0).getCell(1).setText("Valor");
            table.getRow(1).getCell(0).setText("{{itens}}");
            table.getRow(2).getCell(0).setText("[produto]");
            table.getRow(2).getCell(1).setText("[valor]");
            doc.write(out);
            templateBytes = out.toByteArray();
        }

        List<Map<String, Object>> itens = List.of(
                Map.of("produto", "Notebook", "valor", "5000"),
                Map.of("produto", "Monitor", "valor", "1500")
        );

        byte[] renderedBytes = adapter.render(templateBytes, Map.of("itens", itens));

        try (XWPFDocument result = new XWPFDocument(new ByteArrayInputStream(renderedBytes))) {
            XWPFTable table = result.getTables().getFirst();
            List<String> rowsText = table.getRows().stream()
                    .map(row -> row.getCell(0).getText() + "|" + row.getCell(1).getText())
                    .filter(text -> !text.equals("|"))
                    .toList();
            assertThat(rowsText).containsExactly(
                    "Produto|Valor",
                    "Notebook|5000",
                    "Monitor|1500"
            );
        }
    }

    @Test
    void shouldExtractVariablesIncludingImagesSectionsAndLoopTables() throws Exception {
        byte[] templateBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.createParagraph().createRun().setText("Cliente: {{cliente}}");
            doc.createParagraph().createRun().setText("Logo: {{@logo}}");
            doc.createParagraph().createRun().setText("{{?paginas}}");
            doc.createParagraph().createRun().setText("{{titulo}}");
            doc.createParagraph().createRun().setText("{{@foto}}");
            doc.createParagraph().createRun().setText("{{/paginas}}");

            XWPFTable table = doc.createTable(3, 2);
            table.getRow(0).getCell(0).setText("Produto");
            table.getRow(0).getCell(1).setText("Valor");
            table.getRow(1).getCell(0).setText("{{itens}}");
            table.getRow(2).getCell(0).setText("[produto]");
            table.getRow(2).getCell(1).setText("[valor]");

            doc.write(out);
            templateBytes = out.toByteArray();
        }

        List<TemplateVariable> variables = adapter.extractVariables(templateBytes);

        assertThat(variables).extracting(TemplateVariable::name)
                .containsExactly("cliente", "logo", "paginas", "itens");

        TemplateVariable logoVar = variables.get(1);
        assertThat(logoVar.kind()).isEqualTo(VariableKind.IMAGE);
        assertThat(logoVar.repeatable()).isFalse();

        TemplateVariable paginasVar = variables.get(2);
        assertThat(paginasVar.kind()).isEqualTo(VariableKind.SECTION);
        assertThat(paginasVar.repeatable()).isTrue();
        assertThat(paginasVar.fields()).extracting(TemplateVariable::name, TemplateVariable::kind)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("titulo", VariableKind.TEXT),
                        org.assertj.core.groups.Tuple.tuple("foto", VariableKind.IMAGE)
                );

        TemplateVariable itensVar = variables.get(3);
        assertThat(itensVar.kind()).isEqualTo(VariableKind.LIST);
        assertThat(itensVar.repeatable()).isTrue();
        assertThat(itensVar.fields()).extracting(TemplateVariable::name)
                .containsExactly("produto", "valor");
    }

    @Test
    void shouldRejectNegativeOrInvalidImageDimensions() throws Exception {
        byte[] templateBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.createParagraph().createRun().setText("Logo: {{@logo}}");
            doc.write(out);
            templateBytes = out.toByteArray();
        }

        String logoBase64 = createSamplePngBase64(Color.BLUE);

        assertThatThrownBy(() -> adapter.render(
                templateBytes,
                Map.of("logo", Map.of("base64", logoBase64, "width", -10, "height", 40))))
                .isInstanceOf(DocumentGenerationException.class)
                .hasMessageContaining("positivo");

        assertThatThrownBy(() -> adapter.render(
                templateBytes,
                Map.of("logo", Map.of("base64", logoBase64, "width", "abc", "height", 40))))
                .isInstanceOf(DocumentGenerationException.class)
                .hasMessageContaining("inválida");

        assertThatThrownBy(() -> adapter.render(
                templateBytes,
                Map.of("logo", Map.of("base64", logoBase64, "widthCm", "not-a-double", "heightCm", 2.0))))
                .isInstanceOf(DocumentGenerationException.class)
                .hasMessageContaining("inválida");

        assertThatThrownBy(() -> adapter.render(
                templateBytes,
                Map.of("logo", Map.of("base64", "%%%invalid-base64%%%"))))
                .isInstanceOf(DocumentGenerationException.class)
                .hasMessageContaining("Base64 inválido");

        // Imagem excedendo 10 MB decodificados
        String oversizedBase64 = Base64.getEncoder().encodeToString(new byte[10 * 1024 * 1024 + 1]);
        assertThatThrownBy(() -> adapter.render(
                templateBytes,
                Map.of("logo", Map.of("base64", oversizedBase64))))
                .isInstanceOf(DocumentGenerationException.class)
                .hasMessageContaining("tamanho máximo");

        // Dimensão inteira como String válida + bytes que não são imagem conhecida (fallback detectPictureType)
        String randomBase64 = Base64.getEncoder().encodeToString("plain-bytes-not-png".getBytes());
        byte[] okWithStringWidth = adapter.render(
                templateBytes,
                Map.of("logo", Map.of("base64", randomBase64, "width", "80", "height", "40"), "num", 123));
        assertThat(okWithStringWidth).isNotEmpty();
    }

    @Test
    void shouldCoverBulletListsCmDimensionsPictureTypesMergeVariablesAndCorruptedDocx() throws Exception {
        byte[] templateBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.createParagraph().createRun().setText("Cliente: {{cliente}} {{cliente}}");
            doc.createParagraph().createRun().setText("Empresa: {{empresa.nome}}");
            doc.createParagraph().createRun().setText("Tópicos: {{*topicos}}");
            doc.createParagraph().createRun().setText("Tabela: {{#tabela}}");
            doc.createParagraph().createRun().setText("Logo1: {{@logo1}} Logo2: {{@logo2}} Logo3: {{@logo3}}");
            doc.createParagraph().createRun().setText("Logo4: {{@logo4}} Logo5: {{@logo5}} Logo6: {{@logo6}}");
            doc.createParagraph().createRun().setText("Logo7: {{@logo7}} Logo8: {{@logo8}}");
            doc.createParagraph().createRun().setText("{{?sec}}{{a}}{{/sec}} {{?sec}}{{b}}{{/sec}}");

            XWPFTable table = doc.createTable(2, 2);
            table.getRow(0).getCell(0).setText("{{fotos}} [@miniatura]");
            table.getRow(1).getCell(0).setText("sem tag");

            doc.write(out);
            templateBytes = out.toByteArray();
        }

        List<TemplateVariable> vars = adapter.extractVariables(templateBytes);
        assertThat(vars).extracting(TemplateVariable::name)
                .contains("cliente", "topicos", "tabela", "sec", "fotos");

        String png = createSamplePngBase64(Color.BLUE);
        Map<String, Object> data = new java.util.LinkedHashMap<>();
        data.put("cliente", null);
        data.put("empresa", Map.of("nome", "RSS"));
        List<Object> bullets = new java.util.ArrayList<>();
        bullets.add("Item 1");
        bullets.add(null);
        data.put("topicos", bullets);
        data.put("logo1", Map.of("base64", png, "widthCm", "2.5", "heightCm", 1.5, "alt", "Logo Alt"));
        data.put("logo2", png);
        data.put("logo3", Map.of("base64", "   "));
        data.put("logo4", "data:image/jpeg;base64," + png);
        data.put("logo5", "data:image/gif;base64," + png);
        data.put("logo6", "data:image/bmp;base64," + png);
        data.put("logo7", "data:image/tiff;base64," + png);
        data.put("logo8", "data:image/webp;base64," + png);
        data.put("extraSvg", "data:image/svg+xml;base64," + Base64.getEncoder().encodeToString("<svg/>".getBytes()));
        data.put("sec", List.of(Map.of("a", "1", "b", "2")));
        data.put("fotos", "not-a-list");

        byte[] rendered = adapter.render(templateBytes, data);
        assertThat(rendered).isNotEmpty();

        // Render com mapa nulo
        assertThat(adapter.render(templateBytes, null)).isNotEmpty();

        // Corrompido
        byte[] corrupted = "not-a-docx".getBytes();
        assertThatThrownBy(() -> adapter.extractVariables(corrupted))
                .isInstanceOf(br.com.rss.docgenerator.core.exception.InvalidTemplateFileException.class);
        assertThatThrownBy(() -> adapter.render(corrupted, Map.of()))
                .isInstanceOf(DocumentGenerationException.class);
    }

    private String createSamplePngBase64(Color color) throws Exception {
        BufferedImage image = new BufferedImage(20, 10, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(color);
        g2d.fillRect(0, 0, 20, 10);
        g2d.dispose();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        }
    }
}
