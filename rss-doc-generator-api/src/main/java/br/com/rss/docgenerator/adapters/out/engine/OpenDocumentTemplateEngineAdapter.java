package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.adapters.out.engine.Base64ImageCodec.DecodedImage;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.ports.out.OpenDocumentTemplateEngineOutputPort;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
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
 * placeholders de imagem Base64 {@code ${@logo}} (convertidos para arquivos binários em {@code Pictures/})
 * e compatibilidade com sintaxe {@code <#...>}.
 */
@Component
@RequiredArgsConstructor
public class OpenDocumentTemplateEngineAdapter implements OpenDocumentTemplateEngineOutputPort {

    private static final Set<String> TEMPLATE_XML_ENTRIES = Set.of("content.xml", "styles.xml");
    private static final String MIMETYPE_ENTRY = "mimetype";
    private static final String MANIFEST_ENTRY = "META-INF/manifest.xml";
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
    private static final Pattern ODS_PARAGRAPH_IMAGE_MARKER_PATTERN = Pattern.compile(
            "<text:p\\b[^>]*>\\s*(<rss-img-marker\\b[^>]*>[\\s\\S]*?</rss-img-marker>)\\s*</text:p>");
    private static final Pattern IMAGE_MARKER_PATTERN = Pattern.compile(
            "<rss-img-marker\\b([^>]*)>([\\s\\S]*?)</rss-img-marker>");
    private static final Pattern MARKER_ATTR_PATTERN = Pattern.compile("([a-zA-Z]+)=\"([^\"]*)\"");
    private static final String PAGE_BREAK_MARKER = "[[PAGE_BREAK]]";
    private static final String PAGE_BREAK_STYLE_NAME = "RssPageBreak";
    private static final String PAGE_BREAK_STYLE_XML =
            "<style:style style:name=\"" + PAGE_BREAK_STYLE_NAME + "\" style:family=\"paragraph\">"
                    + "<style:paragraph-properties fo:break-after=\"page\" "
                    + "fo:margin-top=\"0cm\" fo:margin-bottom=\"0cm\"/>"
                    + "</style:style>";

    private final FreeMarkerTextTemplateEngineAdapter freeMarkerEngine;

    @Override
    public byte[] render(TemplateType type, byte[] templateContent, Map<String, Object> data) {
        Map<String, byte[]> entries = readZipEntries(templateContent, type);
        if (!entries.containsKey("content.xml")) {
            throw new DocumentGenerationException(
                    "O arquivo " + type.name() + " não contém 'content.xml' válido.");
        }

        Map<String, EmbeddedOdfImage> embeddedImages = new LinkedHashMap<>();
        Map<String, String> digestToHref = new HashMap<>();
        AtomicInteger imageCounter = new AtomicInteger(1);
        Map<String, byte[]> renderedEntries = new LinkedHashMap<>();

        for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
            String name = entry.getKey();
            if (TEMPLATE_XML_ENTRIES.contains(name)) {
                String rawXml = new String(entry.getValue(), StandardCharsets.UTF_8);
                String normalizedXml = normalizeForRendering(type, rawXml);
                byte[] renderedBytes = freeMarkerEngine.render(
                        TemplateType.XML,
                        normalizedXml.getBytes(StandardCharsets.UTF_8),
                        data);
                String renderedXml = new String(renderedBytes, StandardCharsets.UTF_8);
                if (renderedXml.contains("<rss-img-marker")) {
                    renderedXml = materializeEmbeddedImages(
                            type, renderedXml, embeddedImages, digestToHref, imageCounter);
                }
                renderedEntries.put(name, renderedXml.getBytes(StandardCharsets.UTF_8));
            } else {
                renderedEntries.put(name, entry.getValue());
            }
        }

        if (!embeddedImages.isEmpty() && renderedEntries.containsKey(MANIFEST_ENTRY)) {
            String manifestXml = new String(renderedEntries.get(MANIFEST_ENTRY), StandardCharsets.UTF_8);
            String updatedManifest = appendManifestEntries(manifestXml, embeddedImages);
            renderedEntries.put(MANIFEST_ENTRY, updatedManifest.getBytes(StandardCharsets.UTF_8));
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
                ZipOutputStream zos = new ZipOutputStream(out, StandardCharsets.UTF_8)) {

            // OASIS ODF exige que 'mimetype' seja a primeira entrada, sem compressão (STORED)
            if (renderedEntries.containsKey(MIMETYPE_ENTRY)) {
                writeStoredEntry(zos, MIMETYPE_ENTRY, renderedEntries.get(MIMETYPE_ENTRY));
            }

            for (Map.Entry<String, byte[]> entry : renderedEntries.entrySet()) {
                String name = entry.getKey();
                if (MIMETYPE_ENTRY.equals(name)) {
                    continue;
                }
                writeDeflatedEntry(zos, name, entry.getValue());
            }

            for (EmbeddedOdfImage image : embeddedImages.values()) {
                writeDeflatedEntry(zos, image.href(), image.bytes());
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

    private String normalizeForRendering(TemplateType type, String rawXml) {
        String normalized = normalizeDirectivesOnly(rawXml);
        if (type.supportsImages()) {
            normalized = expandImagePlaceholders(normalized);
        }
        if (type.supportsPageBreak()) {
            normalized = expandPageBreakMarkers(normalized);
        }
        return normalized;
    }

    private String expandPageBreakMarkers(String xml) {
        if (!xml.contains(PAGE_BREAK_MARKER)) {
            return xml;
        }
        String prepared = ensurePageBreakStyle(xml);
        Matcher matcher = TEXT_PARAGRAPH_PATTERN.matcher(prepared);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String block = matcher.group();
            String plainText = unescapeXmlEntities(XML_TAG_PATTERN.matcher(block).replaceAll("")).trim();
            if (PAGE_BREAK_MARKER.equals(plainText)) {
                String replacement = "<text:p text:style-name=\"" + PAGE_BREAK_STYLE_NAME + "\"/>";
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            } else {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(block));
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String ensurePageBreakStyle(String xml) {
        if (xml.contains("style:name=\"" + PAGE_BREAK_STYLE_NAME + "\"")) {
            return xml;
        }
        int autoStylesClose = xml.indexOf("</office:automatic-styles>");
        if (autoStylesClose >= 0) {
            return xml.substring(0, autoStylesClose) + PAGE_BREAK_STYLE_XML + xml.substring(autoStylesClose);
        }
        int bodyStart = xml.indexOf("<office:body");
        if (bodyStart >= 0) {
            String block = "<office:automatic-styles>" + PAGE_BREAK_STYLE_XML + "</office:automatic-styles>";
            return xml.substring(0, bodyStart) + block + xml.substring(bodyStart);
        }
        return xml;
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
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String expr = matcher.group(1);
            String replacement = "<#if (" + expr + ")??>"
                    + "<#if (" + expr + ")?is_hash>"
                    + "<rss-img-marker"
                    + " width=\"${((" + expr + ").width)!''}\""
                    + " height=\"${((" + expr + ").height)!''}\""
                    + " widthCm=\"${((" + expr + ").widthCm)!''}\""
                    + " heightCm=\"${((" + expr + ").heightCm)!''}\">"
                    + "${((" + expr + ").base64)!''}"
                    + "</rss-img-marker>"
                    + "<#else>"
                    + "<rss-img-marker>${(" + expr + ")!''}</rss-img-marker>"
                    + "</#if></#if>";
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String materializeEmbeddedImages(
            TemplateType type,
            String renderedXml,
            Map<String, EmbeddedOdfImage> embeddedImages,
            Map<String, String> digestToHref,
            AtomicInteger imageCounter) {

        String working = type == TemplateType.ODS
                ? unwrapOdsImageParagraphs(renderedXml)
                : renderedXml;

        Matcher matcher = IMAGE_MARKER_PATTERN.matcher(working);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            Map<String, String> attrs = parseMarkerAttributes(matcher.group(1));
            String rawBase64 = unescapeXmlEntities(matcher.group(2)).trim();
            Optional<DecodedImage> decodedOpt = Base64ImageCodec.decodeBase64(
                    rawBase64,
                    Base64ImageCodec.toInteger(attrs.get("width")),
                    Base64ImageCodec.toInteger(attrs.get("height")),
                    Base64ImageCodec.toDouble(attrs.get("widthCm")),
                    Base64ImageCodec.toDouble(attrs.get("heightCm"))
            );
            if (decodedOpt.isEmpty()) {
                matcher.appendReplacement(sb, "");
                continue;
            }

            DecodedImage decoded = decodedOpt.get();
            String href = registerEmbeddedImage(decoded, embeddedImages, digestToHref, imageCounter);
            String frameName = "RssImg" + imageCounter.getAndIncrement();
            String widthCm = formatCm(decoded.widthCm());
            String heightCm = formatCm(decoded.heightCm());

            String frameXml = type == TemplateType.ODS
                    ? "<draw:frame draw:name=\"" + frameName + "\" svg:width=\"" + widthCm
                            + "\" svg:height=\"" + heightCm + "\" svg:x=\"0.1cm\" svg:y=\"0.1cm\">"
                            + "<draw:image xlink:href=\"" + href
                            + "\" xlink:type=\"simple\" xlink:show=\"embed\" xlink:actuate=\"onLoad\"/>"
                            + "</draw:frame>"
                    : "<draw:frame draw:name=\"" + frameName + "\" text:anchor-type=\"as-char\" svg:width=\""
                            + widthCm + "\" svg:height=\"" + heightCm + "\">"
                            + "<draw:image xlink:href=\"" + href
                            + "\" xlink:type=\"simple\" xlink:show=\"embed\" xlink:actuate=\"onLoad\"/>"
                            + "</draw:frame>";
            matcher.appendReplacement(sb, Matcher.quoteReplacement(frameXml));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String unwrapOdsImageParagraphs(String xml) {
        return ODS_PARAGRAPH_IMAGE_MARKER_PATTERN.matcher(xml).replaceAll("$1");
    }

    private Map<String, String> parseMarkerAttributes(String rawAttrs) {
        Map<String, String> attrs = new HashMap<>();
        if (rawAttrs == null || rawAttrs.isBlank()) {
            return attrs;
        }
        Matcher attrMatcher = MARKER_ATTR_PATTERN.matcher(rawAttrs);
        while (attrMatcher.find()) {
            attrs.put(attrMatcher.group(1), attrMatcher.group(2));
        }
        return attrs;
    }

    private String registerEmbeddedImage(
            DecodedImage decoded,
            Map<String, EmbeddedOdfImage> embeddedImages,
            Map<String, String> digestToHref,
            AtomicInteger imageCounter) {

        String digest = computeSha256(decoded.bytes());
        String existingHref = digestToHref.get(digest);
        if (existingHref != null) {
            return existingHref;
        }
        String href = "Pictures/rss_img_" + imageCounter.getAndIncrement() + "." + decoded.extension();
        digestToHref.put(digest, href);
        embeddedImages.put(href, new EmbeddedOdfImage(href, decoded.mediaType(), decoded.bytes()));
        return href;
    }

    private String appendManifestEntries(String manifestXml, Map<String, EmbeddedOdfImage> embeddedImages) {
        int closeIdx = manifestXml.lastIndexOf("</manifest:manifest>");
        if (closeIdx < 0) {
            return manifestXml;
        }
        StringBuilder additions = new StringBuilder();
        for (EmbeddedOdfImage image : embeddedImages.values()) {
            if (!manifestXml.contains("manifest:full-path=\"" + image.href() + "\"")) {
                additions.append("  <manifest:file-entry manifest:full-path=\"")
                        .append(image.href())
                        .append("\" manifest:media-type=\"")
                        .append(image.mediaType())
                        .append("\"/>\n");
            }
        }
        return manifestXml.substring(0, closeIdx) + additions + manifestXml.substring(closeIdx);
    }

    private String formatCm(double cm) {
        return String.format(Locale.ROOT, "%.2fcm", Math.max(0.2, cm));
    }

    private String computeSha256(byte[] content) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(content));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível na JVM.", ex);
        }
    }

    private String ensureImageNamespaces(String xml) {
        int rootStart = xml.indexOf("<office:document-content");
        if (rootStart < 0) {
            rootStart = xml.indexOf("<office:document-styles");
        }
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
        if (!rootTag.contains("xmlns:xlink=")) {
            additions.append(" xmlns:xlink=\"http://www.w3.org/1999/xlink\"");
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

    private void writeDeflatedEntry(ZipOutputStream zos, String name, byte[] data) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(data);
        zos.closeEntry();
    }

    private record EmbeddedOdfImage(String href, String mediaType, byte[] bytes) {
    }
}
