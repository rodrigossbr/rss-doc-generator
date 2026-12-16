package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.ports.out.OpenDocumentTemplateEngineOutputPort;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Motor OpenDocument (ISO/IEC 26300) para templates .odt e .ods.
 * Processa content.xml e styles.xml com FreeMarker (XMLOutputFormat) preservando
 * a estrutura ZIP OASIS (incluindo entrada 'mimetype' sem compressão na primeira posição).
 */
@Component
@RequiredArgsConstructor
public class OpenDocumentTemplateEngineAdapter implements OpenDocumentTemplateEngineOutputPort {

    private static final Set<String> TEMPLATE_XML_ENTRIES = Set.of("content.xml", "styles.xml");
    private static final String MIMETYPE_ENTRY = "mimetype";
    private static final int MAX_ZIP_ENTRIES = 500;
    private static final long MAX_UNCOMPRESSED_BYTES = 50L * 1024 * 1024;
    private static final long MAX_SINGLE_ENTRY_BYTES = 20L * 1024 * 1024;
    private static final int COPY_BUFFER_SIZE = 8192;

    private final FreeMarkerTextTemplateEngineAdapter freeMarkerEngine;

    @Override
    public byte[] render(TemplateType type, byte[] templateContent, Map<String, Object> data) {
        Map<String, byte[]> entries = readZipEntries(templateContent, type);
        if (!entries.containsKey("content.xml")) {
            throw new DocumentGenerationException(
                    "O arquivo " + type.name() + " não contém 'content.xml' válido.");
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
                ZipOutputStream zos = new ZipOutputStream(out, StandardCharsets.UTF_8)) {

            // OASIS ODF exige que 'mimetype' seja a primeira entrada, sem compressão (STORED)
            if (entries.containsKey(MIMETYPE_ENTRY)) {
                writeStoredEntry(zos, MIMETYPE_ENTRY, entries.get(MIMETYPE_ENTRY));
            }

            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                String name = entry.getKey();
                if (MIMETYPE_ENTRY.equals(name)) {
                    continue;
                }

                byte[] payload = TEMPLATE_XML_ENTRIES.contains(name)
                        ? freeMarkerEngine.render(TemplateType.XML, entry.getValue(), data)
                        : entry.getValue();

                ZipEntry zipEntry = new ZipEntry(name);
                zos.putNextEntry(zipEntry);
                zos.write(payload);
                zos.closeEntry();
            }

            zos.finish();
            return out.toByteArray();
        } catch (IOException ex) {
            throw new DocumentGenerationException(
                    "Falha ao gerar documento " + type.name() + " (." + type.getExtension() + ").", ex);
        }
    }

    @Override
    public List<TemplateVariable> extractVariables(TemplateType type, byte[] templateContent) {
        Map<String, byte[]> entries = readZipEntries(templateContent, type);
        if (!entries.containsKey("content.xml")) {
            throw new InvalidTemplateFileException(
                    "Arquivo " + type.name() + " inválido: entrada obrigatória 'content.xml' ausente.");
        }

        Map<String, TemplateVariable> merged = new LinkedHashMap<>();
        for (String xmlEntry : TEMPLATE_XML_ENTRIES) {
            byte[] xmlBytes = entries.get(xmlEntry);
            if (xmlBytes == null) {
                continue;
            }
            String xmlSource = new String(xmlBytes, StandardCharsets.UTF_8);
            List<TemplateVariable> vars = freeMarkerEngine.extractVariablesFromXmlSource(xmlSource, type);
            for (TemplateVariable variable : vars) {
                merged.putIfAbsent(variable.name(), variable);
            }
        }
        return List.copyOf(merged.values());
    }

    private Map<String, byte[]> readZipEntries(byte[] zipBytes, TemplateType type) {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        int entryCount = 0;
        long totalBytes = 0;
        byte[] buffer = new byte[COPY_BUFFER_SIZE];

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                entryCount++;
                if (entryCount > MAX_ZIP_ENTRIES) {
                    throw new InvalidTemplateFileException(
                            "Arquivo ." + type.getExtension() + " excede o limite de segurança de "
                                    + MAX_ZIP_ENTRIES + " entradas internas.");
                }
                if (!entry.isDirectory()) {
                    ByteArrayOutputStream entryOut = new ByteArrayOutputStream();
                    long entryBytes = 0;
                    int read;
                    while ((read = zis.read(buffer)) != -1) {
                        entryBytes += read;
                        totalBytes += read;
                        if (entryBytes > MAX_SINGLE_ENTRY_BYTES || totalBytes > MAX_UNCOMPRESSED_BYTES) {
                            throw new InvalidTemplateFileException(
                                    "Arquivo ." + type.getExtension()
                                            + " excede o limite de segurança de tamanho descomprimido (proteção Zip Bomb).");
                        }
                        entryOut.write(buffer, 0, read);
                    }
                    entries.put(entry.getName(), entryOut.toByteArray());
                }
                zis.closeEntry();
            }
            return entries;
        } catch (InvalidTemplateFileException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new InvalidTemplateFileException(
                    "Não foi possível ler o arquivo OpenDocument ." + type.getExtension() + ": " + ex.getMessage());
        }
    }

    private void writeStoredEntry(ZipOutputStream zos, String name, byte[] data) throws IOException {
        CRC32 crc = new CRC32();
        crc.update(data);
        ZipEntry entry = new ZipEntry(name);
        entry.setMethod(ZipEntry.STORED);
        entry.setSize(data.length);
        entry.setCompressedSize(data.length);
        entry.setCrc(crc.getValue());
        zos.putNextEntry(entry);
        zos.write(data);
        zos.closeEntry();
    }
}
