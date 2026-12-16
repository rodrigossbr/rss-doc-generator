package br.com.rss.docgenerator.adapters.out.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;

class OpenDocumentTemplateEngineAdapterTest {

    private final FreeMarkerTextTemplateEngineAdapter textEngine = new FreeMarkerTextTemplateEngineAdapter();
    private final OpenDocumentTemplateEngineAdapter adapter = new OpenDocumentTemplateEngineAdapter(textEngine);
    private final TemplateSampleGeneratorAdapter sampleGenerator = new TemplateSampleGeneratorAdapter();

    @Test
    void shouldExtractVariablesAndRenderOdtWithXmlEscapingAndValidMimetypeEntry() throws Exception {
        byte[] sampleOdt = sampleGenerator.generateSampleFile(TemplateType.ODT);

        List<TemplateVariable> variables = adapter.extractVariables(TemplateType.ODT, sampleOdt);
        assertThat(variables).extracting(TemplateVariable::name)
                .contains("numero", "orgao", "interessado", "assunto", "itens");

        byte[] rendered = adapter.render(TemplateType.ODT, sampleOdt, Map.of(
                "numero", "042/2026",
                "orgao", "Secretaria de Fazenda & Planejamento",
                "interessado", "Diretoria <Geral>",
                "assunto", "Prestação de Contas",
                "itens", List.of(
                        Map.of("descricao", "Licença Livre", "valor", "R$ 0,00")
                )));

        String contentXml = null;
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(rendered))) {
            ZipEntry firstEntry = zis.getNextEntry();
            assertThat(firstEntry).isNotNull();
            assertThat(firstEntry.getName()).isEqualTo("mimetype");
            assertThat(firstEntry.getMethod()).isEqualTo(ZipEntry.STORED);
            assertThat(new String(zis.readAllBytes(), StandardCharsets.UTF_8))
                    .isEqualTo("application/vnd.oasis.opendocument.text");

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if ("content.xml".equals(entry.getName())) {
                    contentXml = new String(zis.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
        }

        assertThat(contentXml).isNotNull();
        assertThat(contentXml).contains("Secretaria de Fazenda &amp; Planejamento");
        assertThat(contentXml).contains("Diretoria &lt;Geral&gt;");
        assertThat(contentXml).contains("Licença Livre");
    }

    @Test
    void shouldExtractVariablesAndRenderOdsSpreadsheet() throws Exception {
        byte[] sampleOds = sampleGenerator.generateSampleFile(TemplateType.ODS);

        List<TemplateVariable> variables = adapter.extractVariables(TemplateType.ODS, sampleOds);
        assertThat(variables).extracting(TemplateVariable::name)
                .contains("orgao", "exercicio", "itens");

        byte[] rendered = adapter.render(TemplateType.ODS, sampleOds, Map.of(
                "orgao", "Secretaria de Educação",
                "exercicio", "2026",
                "itens", List.of(
                        Map.of("rubrica", "Serviço A & B", "valor", "1500.00")
                )));

        String contentXml = null;
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(rendered))) {
            ZipEntry firstEntry = zis.getNextEntry();
            assertThat(firstEntry).isNotNull();
            assertThat(firstEntry.getName()).isEqualTo("mimetype");
            assertThat(firstEntry.getMethod()).isEqualTo(ZipEntry.STORED);

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if ("content.xml".equals(entry.getName())) {
                    contentXml = new String(zis.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
        }

        assertThat(contentXml).isNotNull();
        assertThat(contentXml).contains("Secretaria de Educação");
        assertThat(contentXml).contains("Serviço A &amp; B");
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
