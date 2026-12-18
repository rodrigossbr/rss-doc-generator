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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Motor OpenDocument (ISO/IEC 26300) para templates .odt e .ods.
 * Suporta diretivas FreeMarker em sintaxe XML-válida ({@code [#list ...]}, {@code [/#list]},
 * {@code [#if ...]}, {@code [/#if]}) dentro de parágrafos/linhas de tabela — permitindo abrir,
 * editar e salvar o template diretamente no LibreOffice Writer/Calc sem corrupção — além de
 * placeholders de imagem Base64 {@code ${@logo}} e compatibilidade com sintaxe {@code <#...>}.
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

    private static final Pattern TABLE_ROW_PATTERN = Pattern.compile(
            "<table:table-row\\b[^>]*>[\\s\\S]*?</table:table-row>");
    private static final Pattern TEXT_PARAGRAPH_PATTERN = Pattern.compile(
            "<text:p\\b[^>]*>[\\s\\S]*?</text:p>");
    private static final Pattern XML_TAG_PATTERN = Pattern.compile("<[^>]+>");
    private static final Pattern SQUARE_DIRECTIVE_ONLY_PATTERN = Pattern.compile(
            "^\\s*\\[(/?#(?:list|if|elseif|else|assign|local|sep)\\b[^\\]]*)]\\s*$");
    private static final Pattern INLINE_SQUARE_DIRECTIVE_PATTERN = Pattern.compile(
            "\\[(/?#(?:list|if|elseif|else|assign|local|sep)\\b[^\\]]*)]");
    private static final Pattern IMAGE_PLACEHOLDER_PATTERN = Pattern.compile(
            "\\$\\{\\s*@([a-zA-Z_][a-zA-Z0-9_.]*)\\s*}");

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

                byte[] payload;
                if (TEMPLATE_XML_ENTRIES.contains(name)) {
                    String rawXml = new String(entry.getValue(), StandardCharsets.UTF_8);
                    String normalizedXml = normalizeForRendering(rawXml);
                    payload = freeMarkerEngine.render(
                            TemplateType.XML,
                            normalizedXml.getBytes(StandardCharsets.UTF_8),
                            data);
                } else {
                    payload = entry.getValue();
                }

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
            String rawXml = new String(xmlBytes, StandardCharsets.UTF_8);
            String normalizedForParsing = normalizeDirectivesOnly(rawXml);
            List<TemplateVariable> vars = freeMarkerEngine.extractVariablesFromXmlSource(normalizedForParsing, type);
            for (TemplateVariable variable : vars) {
                merged.putIfAbsent(variable.name(), variable);
            }
        }
        return List.copyOf(merged.values());
    }

    private String normalizeForRendering(String rawXml) {
        String withDirectives = normalizeDirectivesOnly(rawXml);
        return expandImagePlaceholders(withDirectives);
    }

    private String normalizeDirectivesOnly(String rawXml) {
        String step1 = unwrapDirectiveContainers(rawXml, TABLE_ROW_PATTERN);
        String step2 = unwrapDirectiveContainers(step1, TEXT_PARAGRAPH_PATTERN);
        return replaceInlineSquareDirectives(step2);
    }

    private String unwrapDirectiveContainers(String xml, Pattern containerPattern) {
        Matcher matcher = containerPattern.matcher(xml);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String block = matcher.group();
            String plainText = unescapeXmlEntities(XML_TAG_PATTERN.matcher(block).replaceAll("")).trim();
            Matcher dirMatcher = SQUARE_DIRECTIVE_ONLY_PATTERN.matcher(plainText);
            if (dirMatcher.matches()) {
                String ftlDirective = "<" + dirMatcher.group(1) + ">";
                matcher.appendReplacement(sb, Matcher.quoteReplacement(ftlDirective));
            } else {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(block));
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String replaceInlineSquareDirectives(String xml) {
        Matcher matcher = INLINE_SQUARE_DIRECTIVE_PATTERN.matcher(xml);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String body = unescapeXmlEntities(matcher.group(1));
            matcher.appendReplacement(sb, Matcher.quoteReplacement("<" + body + ">"));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String expandImagePlaceholders(String xml) {
        Matcher matcher = IMAGE_PLACEHOLDER_PATTERN.matcher(xml);
        if (!matcher.find()) {
            return xml;
        }
        String prepared = ensureImageNamespaces(xml);
        matcher = IMAGE_PLACEHOLDER_PATTERN.matcher(prepared);
        AtomicInteger counter = new AtomicInteger(1);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String expr = matcher.group(1);
            String frameName = "RssImg" + counter.getAndIncrement();
            String replacement = "<draw:frame draw:name=\"" + frameName
                    + "\" text:anchor-type=\"as-char\" svg:width=\"1.6cm\" svg:height=\"1.6cm\">"
                    + "<draw:image><office:binary-data>"
                    + "<#if (" + expr + ")?is_hash>"
                    + "${((" + expr + ").base64!'')?replace('^data:image/[^;]+;base64,', '', 'r')}"
                    + "<#else>"
                    + "${(" + expr + "!'')?replace('^data:image/[^;]+;base64,', '', 'r')}"
                    + "</#if>"
                    + "</office:binary-data></draw:image></draw:frame>";
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String ensureImageNamespaces(String xml) {
        int rootStart = xml.indexOf("<office:document-content");
        if (rootStart < 0) {
            return xml;
        }
        int rootEnd = xml.indexOf('>', rootStart);
        if (rootEnd < 0) {
            return xml;
        }
        String rootTag = xml.substring(rootStart, rootEnd);
        StringBuilder additions = new StringBuilder();
        if (!rootTag.contains("xmlns:draw=")) {
            additions.append(" xmlns:draw=\"urn:oasis:names:tc:opendocument:xmlns:drawing:1.0\"");
        }
        if (!rootTag.contains("xmlns:svg=")) {
            additions.append(" xmlns:svg=\"urn:oasis:names:tc:opendocument:xmlns:svg-compatible:1.0\"");
        }
        if (additions.isEmpty()) {
            return xml;
        }
        return xml.substring(0, rootEnd) + additions + xml.substring(rootEnd);
    }

    private String unescapeXmlEntities(String text) {
        return text
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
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
