package br.com.rss.docgenerator.adapters.out.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.domain.SampleLogoAsset;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;

class OpenDocumentTemplateEngineAdapterTest {

    private final FreeMarkerTextTemplateEngineAdapter textEngine = new FreeMarkerTextTemplateEngineAdapter();
    private final OpenDocumentTemplateEngineAdapter adapter = new OpenDocumentTemplateEngineAdapter(textEngine);
    private final TemplateSampleGeneratorAdapter sampleGenerator = new TemplateSampleGeneratorAdapter();

    @Test
    void shouldExtractVariablesAndRenderOdtWithValidXmlBeforeAndAfterRendering() throws Exception {
        byte[] sampleOdt = sampleGenerator.generateSampleFile(TemplateType.ODT);
        assertAllXmlEntriesWellFormed(sampleOdt);

        List<TemplateVariable> variables = adapter.extractVariables(TemplateType.ODT, sampleOdt);
        assertThat(variables).extracting(TemplateVariable::name)
                .contains("logo", "titulo", "textoCentral", "numero", "orgao", "interessado",
                        "itens", "lista")
                .doesNotContain("listaPaginas", "PAGE_BREAK");
        assertThat(variables).filteredOn(v -> "logo".equals(v.name()))
                .extracting(TemplateVariable::kind)
                .containsExactly(VariableKind.IMAGE);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", Map.of("base64", SampleLogoAsset.PNG_DATA_URI, "width", 64, "height", 64));
        data.put("titulo", "Certidão & Relatório");
        data.put("textoCentral", "Texto no centro");
        data.put("numero", "042/2026");
        data.put("orgao", "Secretaria de Fazenda & Planejamento");
        data.put("interessado", "Diretoria <Geral>");
        data.put("itens", List.of(Map.of("descricao", "Licença Livre", "valor", "R$ 0,00")));
        data.put("lista", List.of(
                Map.of("logo", SampleLogoAsset.PNG_DATA_URI, "titulo", "Trecho 1", "texto", "Texto 1"),
                Map.of("logo", SampleLogoAsset.PNG_DATA_URI, "titulo", "Trecho 2", "texto", "Texto 2")));

        byte[] rendered = adapter.render(TemplateType.ODT, sampleOdt, data);
        assertAllXmlEntriesWellFormed(rendered);

        Map<String, byte[]> renderedEntries = readAllZipEntriesAndAssertMimetype(
                rendered, "application/vnd.oasis.opendocument.text");
        String contentXml = new String(renderedEntries.get("content.xml"), StandardCharsets.UTF_8);
        String manifestXml = new String(renderedEntries.get("META-INF/manifest.xml"), StandardCharsets.UTF_8);

        assertThat(contentXml).contains("Secretaria de Fazenda &amp; Planejamento");
        assertThat(contentXml).contains("Diretoria &lt;Geral&gt;");
        assertThat(contentXml).contains("Licença Livre");
        assertThat(contentXml).contains("xlink:href=\"Pictures/rss_img_");
        assertThat(contentXml).doesNotContain("<rss-img-marker");
        assertThat(contentXml).contains("style:name=\"RssPageBreak\"");
        assertThat(contentXml).contains("<text:p text:style-name=\"RssPageBreak\"/>");
        assertThat(contentXml).doesNotContain("[[PAGE_BREAK]]");
        assertThat(renderedEntries.keySet()).anyMatch(name -> name.startsWith("Pictures/rss_img_")
                && name.endsWith(".png"));
        assertThat(manifestXml).contains("manifest:full-path=\"Pictures/rss_img_");
        assertThat(manifestXml).contains("manifest:media-type=\"image/png\"");
    }

    @Test
    void shouldExtractVariablesAndRenderOdsSpreadsheetWithValidXmlBeforeAndAfterRendering() throws Exception {
        byte[] sampleOds = sampleGenerator.generateSampleFile(TemplateType.ODS);
        assertAllXmlEntriesWellFormed(sampleOds);

        List<TemplateVariable> variables = adapter.extractVariables(TemplateType.ODS, sampleOds);
        assertThat(variables).extracting(TemplateVariable::name)
                .contains("logo", "titulo", "textoCentral", "orgao", "exercicio", "itens", "lista")
                .doesNotContain("listaPaginas", "PAGE_BREAK");
        assertThat(variables).filteredOn(v -> "logo".equals(v.name()))
                .extracting(TemplateVariable::kind)
                .containsExactly(VariableKind.IMAGE);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", Map.of("base64", SampleLogoAsset.PNG_DATA_URI, "width", 64, "height", 64));
        data.put("titulo", "Balancete");
        data.put("textoCentral", "Resumo");
        data.put("orgao", "Secretaria de Educação");
        data.put("exercicio", "2026");
        data.put("itens", List.of(Map.of("rubrica", "Serviço A & B", "valor", "1500.00")));
        data.put("lista", List.of(
                Map.of("logo", SampleLogoAsset.PNG_DATA_URI, "titulo", "Trecho 1", "texto", "Texto 1"),
                Map.of("logo", SampleLogoAsset.PNG_DATA_URI, "titulo", "Trecho 2", "texto", "Texto 2")));

        byte[] rendered = adapter.render(TemplateType.ODS, sampleOds, data);
        assertAllXmlEntriesWellFormed(rendered);

        Map<String, byte[]> renderedEntries = readAllZipEntriesAndAssertMimetype(
                rendered, "application/vnd.oasis.opendocument.spreadsheet");
        String contentXml = new String(renderedEntries.get("content.xml"), StandardCharsets.UTF_8);
        String manifestXml = new String(renderedEntries.get("META-INF/manifest.xml"), StandardCharsets.UTF_8);

        assertThat(contentXml).contains("Secretaria de Educação");
        assertThat(contentXml).contains("Serviço A &amp; B");
        assertThat(contentXml).contains("<draw:frame ");
        assertThat(contentXml).contains("xlink:href=\"Pictures/rss_img_");
        assertThat(contentXml).doesNotContain("<rss-img-marker");
        assertThat(contentXml).doesNotContain("RssPageBreak");
        assertThat(renderedEntries.keySet()).anyMatch(name -> name.startsWith("Pictures/rss_img_")
                && name.endsWith(".png"));
        assertThat(manifestXml).contains("manifest:full-path=\"Pictures/rss_img_");
    }

    private Map<String, byte[]> readAllZipEntriesAndAssertMimetype(byte[] zipBytes, String expectedMime)
            throws Exception {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry firstEntry = zis.getNextEntry();
            assertThat(firstEntry).isNotNull();
            assertThat(firstEntry.getName()).isEqualTo("mimetype");
            assertThat(firstEntry.getMethod()).isEqualTo(ZipEntry.STORED);
            assertThat(new String(zis.readAllBytes(), StandardCharsets.UTF_8)).isEqualTo(expectedMime);

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    entries.put(entry.getName(), zis.readAllBytes());
                }
            }
        }
        assertThat(entries).containsKey("content.xml");
        return entries;
    }

    private void assertAllXmlEntriesWellFormed(byte[] zipBytes) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory() && entry.getName().endsWith(".xml")) {
                    byte[] xmlBytes = zis.readAllBytes();
                    factory.newDocumentBuilder().parse(new ByteArrayInputStream(xmlBytes));
                }
            }
        }
    }

    @Test
    void shouldRejectArchiveWithoutContentXml() {
        byte[] notOpenDoc = new byte[]{0x50, 0x4B, 0x05, 0x06, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};

        assertThatThrownBy(() -> adapter.extractVariables(TemplateType.ODT, notOpenDoc))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("content.xml");
    }

    @Test
    void shouldRejectZipWithTooManyEntriesAsZipBombProtection() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (int i = 0; i < 505; i++) {
                zos.putNextEntry(new ZipEntry("entry-" + i + ".txt"));
                zos.write("x".getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
        }

        assertThatThrownBy(() -> adapter.extractVariables(TemplateType.ODT, baos.toByteArray()))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("limite de segurança");
    }

    @Test
    void shouldHandleMissingContentXmlOnRenderDirectoryEntriesAndNoMimetype() throws Exception {
        // Sem content.xml no render()
        byte[] emptyZip = new byte[]{0x50, 0x4B, 0x05, 0x06, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        assertThatThrownBy(() -> adapter.render(TemplateType.ODT, emptyZip, Map.of()))
                .isInstanceOf(br.com.rss.docgenerator.core.exception.DocumentGenerationException.class)
                .hasMessageContaining("content.xml");

        // ZIP válido com diretório e content.xml mas sem mimetype nem styles.xml
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            zos.putNextEntry(new ZipEntry("META-INF/"));
            zos.closeEntry();
            zos.putNextEntry(new ZipEntry("content.xml"));
            zos.write("<root>${nome}</root>".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        assertThat(adapter.extractVariables(TemplateType.ODT, baos.toByteArray())).hasSize(1);
        assertThat(adapter.render(TemplateType.ODT, baos.toByteArray(), Map.of("nome", "Ana"))).isNotEmpty();

        // ZIP com entrada gigante (> 20 MB descomprimidos) -> proteção Zip Bomb por tamanho
        ByteArrayOutputStream bombOut = new ByteArrayOutputStream();
        byte[] chunk = new byte[1024 * 1024];
        try (ZipOutputStream zos = new ZipOutputStream(bombOut)) {
            zos.putNextEntry(new ZipEntry("content.xml"));
            for (int i = 0; i < 21; i++) {
                zos.write(chunk);
            }
            zos.closeEntry();
        }
        assertThatThrownBy(() -> adapter.extractVariables(TemplateType.ODT, bombOut.toByteArray()))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("Zip Bomb");

        // ZIP corrompido (cortado no meio da entrada comprimida) -> dispara EOFException/ZipException
        byte[] validBytes = sampleGenerator.generateSampleFile(TemplateType.ODT);
        byte[] truncatedZip = java.util.Arrays.copyOf(validBytes, validBytes.length / 2);
        assertThatThrownBy(() -> adapter.extractVariables(TemplateType.ODT, truncatedZip))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("OpenDocument");
    }
}
