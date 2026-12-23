package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.ports.out.WordTemplateEngineOutputPort;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.config.ConfigureBuilder;
import com.deepoove.poi.data.Numberings;
import com.deepoove.poi.data.PictureRenderData;
import com.deepoove.poi.data.PictureType;
import com.deepoove.poi.data.Pictures;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.deepoove.poi.template.BlockTemplate;
import com.deepoove.poi.template.ElementTemplate;
import com.deepoove.poi.template.MetaTemplate;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;

@Component
public class PoiTlWordTemplateEngineAdapter implements WordTemplateEngineOutputPort {

    private static final int MAX_INSPECTION_CACHE_SIZE = 256;
    private static final int MAX_IMAGE_BYTES = 10 * 1024 * 1024;
    private static final String PAGE_BREAK_MARKER = "[[PAGE_BREAK]]";
    private static final Pattern DATA_URI_IMAGE_PATTERN =
            Pattern.compile("^data:image/([a-zA-Z0-9.+-]+);base64,(.+)$", Pattern.DOTALL);
    private static final Pattern TABLE_LOOP_TAG_PATTERN =
            Pattern.compile("\\{\\{\\s*([a-zA-Z0-9_.-]+)\\s*}}");
    private static final Pattern BRACKET_FIELD_PATTERN =
            Pattern.compile("\\[\\s*(@?)([a-zA-Z0-9_.-]+)\\s*]");

    private final Map<String, TemplateInspection> inspectionCache = Collections.synchronizedMap(
            new LinkedHashMap<>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, TemplateInspection> eldest) {
                    return size() > MAX_INSPECTION_CACHE_SIZE;
                }
            });

    @Override
    public byte[] render(byte[] templateContent, Map<String, Object> data) {
        try {
            TemplateInspection inspection = getOrInspectTemplate(templateContent);

            Map<String, Object> preparedData = prepareDataMap(
                    data != null ? data : Map.of(),
                    inspection.imageTags(),
                    inspection.bulletListTags());

            ConfigureBuilder configBuilder = Configure.builder();
            LoopRowTableRenderPolicy loopRowPolicy = new LoopRowTableRenderPolicy();
            for (String tableLoopTag : inspection.tableLoopTags().keySet()) {
                if (preparedData.get(tableLoopTag) instanceof List<?>) {
                    configBuilder.bind(tableLoopTag, loopRowPolicy);
                }
            }

            try (ByteArrayInputStream inputStream = new ByteArrayInputStream(templateContent);
                    XWPFTemplate template = XWPFTemplate.compile(inputStream, configBuilder.build())
                            .render(preparedData);
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

                applyPageBreakMarkers(template.getXWPFDocument());
                template.write(outputStream);
                return outputStream.toByteArray();
            }
        } catch (IOException | RuntimeException ex) {
            if (ex instanceof DocumentGenerationException dge) {
                throw dge;
            }
            throw new DocumentGenerationException("Falha ao processar o template Word (.docx).", ex);
        }
    }

    @Override
    public List<TemplateVariable> extractVariables(byte[] templateContent) {
        try {
            return getOrInspectTemplate(templateContent).variables();
        } catch (IOException | RuntimeException ex) {
            throw new InvalidTemplateFileException(
                    "Não foi possível analisar as variáveis do template Word (.docx): " + ex.getMessage());
        }
    }

    private TemplateInspection getOrInspectTemplate(byte[] templateContent) throws IOException {
        String digest = computeSha256(templateContent);
        TemplateInspection cached = inspectionCache.get(digest);
        if (cached != null) {
            return cached;
        }
        TemplateInspection inspected = inspectTemplate(templateContent);
        inspectionCache.put(digest, inspected);
        return inspected;
    }

    private String computeSha256(byte[] content) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(content));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível na JVM.", ex);
        }
    }

    private TemplateInspection inspectTemplate(byte[] templateContent) throws IOException {
        Map<String, List<TemplateVariable>> tableLoopTags = detectLoopRowTables(templateContent);
        Set<String> imageTags = new HashSet<>();
        Set<String> bulletListTags = new HashSet<>();

        for (List<TemplateVariable> tableFields : tableLoopTags.values()) {
            for (TemplateVariable field : tableFields) {
                if (field.kind() == VariableKind.IMAGE) {
                    imageTags.add(field.name());
                }
            }
        }

        List<TemplateVariable> variables;
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(templateContent);
                XWPFTemplate compiled = XWPFTemplate.compile(inputStream)) {

            variables = collectVariables(
                    compiled.getElementTemplates(),
                    tableLoopTags,
                    imageTags,
                    bulletListTags);
        }

        return new TemplateInspection(variables, imageTags, bulletListTags, tableLoopTags);
    }

    private List<TemplateVariable> collectVariables(
            List<MetaTemplate> metaTemplates,
            Map<String, List<TemplateVariable>> tableLoopTags,
            Set<String> imageTags,
            Set<String> bulletListTags) {

        Map<String, TemplateVariable> merged = new LinkedHashMap<>();
        if (metaTemplates == null) {
            return List.of();
        }

        for (MetaTemplate meta : metaTemplates) {
            if (meta instanceof BlockTemplate block) {
                String name = block.getStartMark() != null
                        ? block.getStartMark().getTagName()
                        : block.variable();
                if (name == null || name.isBlank()) {
                    continue;
                }
                List<TemplateVariable> children = collectVariables(
                        block.getTemplates(),
                        tableLoopTags,
                        imageTags,
                        bulletListTags);
                TemplateVariable sectionVar = new TemplateVariable(
                        name,
                        VariableKind.SECTION,
                        true,
                        children);
                mergeVariable(merged, sectionVar);
            } else if (meta instanceof ElementTemplate element) {
                String name = element.getTagName();
                if (name == null || name.isBlank()) {
                    continue;
                }

                if (tableLoopTags.containsKey(name)) {
                    TemplateVariable listVar = new TemplateVariable(
                            name,
                            VariableKind.LIST,
                            true,
                            tableLoopTags.get(name));
                    mergeVariable(merged, listVar);
                    continue;
                }

                VariableKind kind = mapSignToKind(element.getSign());
                if (kind == VariableKind.IMAGE) {
                    imageTags.add(name);
                } else if (kind == VariableKind.LIST) {
                    bulletListTags.add(name);
                }

                boolean repeatable = kind == VariableKind.LIST
                        || kind == VariableKind.TABLE
                        || kind == VariableKind.SECTION;

                mergeVariable(merged, new TemplateVariable(name, kind, repeatable, List.of()));
            }
        }

        return List.copyOf(merged.values());
    }

    private void mergeVariable(Map<String, TemplateVariable> target, TemplateVariable candidate) {
        TemplateVariable existing = target.get(candidate.name());
        if (existing == null) {
            target.put(candidate.name(), candidate);
            return;
        }
        Map<String, TemplateVariable> combinedFields = new LinkedHashMap<>();
        for (TemplateVariable field : existing.fields()) {
            combinedFields.put(field.name(), field);
        }
        for (TemplateVariable field : candidate.fields()) {
            mergeVariable(combinedFields, field);
        }
        VariableKind kind = existing.kind() == VariableKind.TEXT ? candidate.kind() : existing.kind();
        boolean repeatable = existing.repeatable() || candidate.repeatable();
        target.put(candidate.name(), new TemplateVariable(
                candidate.name(),
                kind,
                repeatable,
                List.copyOf(combinedFields.values())));
    }

    private VariableKind mapSignToKind(Character sign) {
        if (sign == null || sign == '\0') {
            return VariableKind.TEXT;
        }
        return switch (sign) {
            case '@' -> VariableKind.IMAGE;
            case '#' -> VariableKind.TABLE;
            case '*' -> VariableKind.LIST;
            case '?' -> VariableKind.SECTION;
            default -> VariableKind.TEXT;
        };
    }

    private Map<String, List<TemplateVariable>> detectLoopRowTables(byte[] templateContent) throws IOException {
        Map<String, List<TemplateVariable>> result = new LinkedHashMap<>();
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(templateContent);
                XWPFDocument document = new XWPFDocument(inputStream)) {

            for (XWPFTable table : document.getTables()) {
                List<XWPFTableRow> rows = table.getRows();
                for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
                    String rowText = extractRowText(rows.get(rowIndex));
                    Matcher tagMatcher = TABLE_LOOP_TAG_PATTERN.matcher(rowText);
                    if (!tagMatcher.find()) {
                        continue;
                    }
                    String candidateTag = tagMatcher.group(1);
                    String fieldsSource = rowIndex + 1 < rows.size()
                            ? extractRowText(rows.get(rowIndex + 1))
                            : "";
                    List<TemplateVariable> bracketFields = extractBracketFields(fieldsSource);
                    if (bracketFields.isEmpty()) {
                        bracketFields = extractBracketFields(rowText);
                    }
                    if (!bracketFields.isEmpty()) {
                        result.put(candidateTag, bracketFields);
                    }
                }
            }
        }
        return result;
    }

    private String extractRowText(XWPFTableRow row) {
        StringBuilder sb = new StringBuilder();
        for (XWPFTableCell cell : row.getTableCells()) {
            if (cell != null && cell.getText() != null) {
                sb.append(' ').append(cell.getText());
            }
        }
        return sb.toString();
    }

    private List<TemplateVariable> extractBracketFields(String text) {
        Map<String, TemplateVariable> fields = new LinkedHashMap<>();
        Matcher matcher = BRACKET_FIELD_PATTERN.matcher(text);
        while (matcher.find()) {
            String prefix = matcher.group(1);
            String fieldName = matcher.group(2);
            VariableKind kind = "@".equals(prefix) ? VariableKind.IMAGE : VariableKind.TEXT;
            fields.putIfAbsent(fieldName, TemplateVariable.simple(fieldName, kind));
        }
        return List.copyOf(fields.values());
    }

    private Map<String, Object> prepareDataMap(
            Map<String, Object> source,
            Set<String> imageTags,
            Set<String> bulletListTags) {

        Map<String, Object> prepared = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            prepared.put(key, prepareValue(key, value, imageTags, bulletListTags));
        }
        return prepared;
    }

    @SuppressWarnings("unchecked")
    private Object prepareValue(
            String key,
            Object value,
            Set<String> imageTags,
            Set<String> bulletListTags) {

        if (value == null) {
            return null;
        }

        if (value instanceof Map<?, ?> rawMap) {
            Map<String, Object> map = (Map<String, Object>) rawMap;
            if (isBase64ImageObject(map)) {
                return buildPictureFromMap(map);
            }
            return prepareDataMap(map, imageTags, bulletListTags);
        }

        if (value instanceof String strValue) {
            if (isDataUriImage(strValue) || imageTags.contains(key)) {
                return buildPictureFromBase64(strValue, null, null, null, null, null);
            }
            return strValue;
        }

        if (value instanceof List<?> list) {
            if (bulletListTags.contains(key) && !list.isEmpty() && !(list.getFirst() instanceof Map<?, ?>)) {
                String[] items = list.stream()
                        .map(item -> item == null ? "" : String.valueOf(item))
                        .toArray(String[]::new);
                return Numberings.ofBullet(items).create();
            }

            List<Object> convertedList = new ArrayList<>(list.size());
            for (Object item : list) {
                convertedList.add(prepareValue(key, item, imageTags, bulletListTags));
            }
            return convertedList;
        }

        return value;
    }

    private boolean isDataUriImage(String value) {
        return value != null && DATA_URI_IMAGE_PATTERN.matcher(value.trim()).matches();
    }

    private boolean isBase64ImageObject(Map<String, Object> map) {
        return map.containsKey("base64") && map.get("base64") instanceof String;
    }

    private PictureRenderData buildPictureFromMap(Map<String, Object> map) {
        String base64 = (String) map.get("base64");
        Integer width = toInteger(map.get("width"));
        Integer height = toInteger(map.get("height"));
        Double widthCm = toDouble(map.get("widthCm"));
        Double heightCm = toDouble(map.get("heightCm"));
        String alt = map.get("alt") != null ? String.valueOf(map.get("alt")) : null;
        return buildPictureFromBase64(base64, width, height, widthCm, heightCm, alt);
    }

    private PictureRenderData buildPictureFromBase64(
            String rawBase64,
            Integer width,
            Integer height,
            Double widthCm,
            Double heightCm,
            String alt) {

        if (rawBase64 == null || rawBase64.isBlank()) {
            return null;
        }

        String trimmed = rawBase64.trim();
        PictureType declaredType = null;
        String base64Payload = trimmed;

        Matcher dataUriMatcher = DATA_URI_IMAGE_PATTERN.matcher(trimmed);
        if (dataUriMatcher.matches()) {
            declaredType = resolvePictureType(dataUriMatcher.group(1));
            base64Payload = dataUriMatcher.group(2);
        }

        byte[] imageBytes;
        try {
            imageBytes = Base64.getMimeDecoder().decode(base64Payload);
        } catch (IllegalArgumentException ex) {
            throw new DocumentGenerationException("Conteúdo Base64 inválido para a imagem do template.", ex);
        }

        if (imageBytes.length == 0 || imageBytes.length > MAX_IMAGE_BYTES) {
            throw new DocumentGenerationException(
                    "Imagem em Base64 excede o tamanho máximo permitido de 10 MB ou está vazia.");
        }

        validatePositiveDimension("width", width);
        validatePositiveDimension("height", height);
        validatePositiveDimension("widthCm", widthCm);
        validatePositiveDimension("heightCm", heightCm);

        PictureType effectiveType = declaredType != null
                ? declaredType
                : detectPictureType(imageBytes);

        Pictures.PictureBuilder builder = Pictures.ofBytes(imageBytes, effectiveType);
        if (width != null && height != null) {
            builder.size(width, height);
        } else if (widthCm != null && heightCm != null) {
            builder.sizeInCm(widthCm, heightCm);
        } else {
            builder.fitSize();
        }
        if (alt != null && !alt.isBlank()) {
            builder.altMeta(alt);
        }
        return builder.create();
    }

    private PictureType detectPictureType(byte[] imageBytes) {
        try {
            PictureType suggested = PictureType.suggestFileType(imageBytes);
            return suggested != null ? suggested : PictureType.PNG;
        } catch (RuntimeException ex) {
            return PictureType.PNG;
        }
    }

    private PictureType resolvePictureType(String mimeSubtype) {
        String normalized = mimeSubtype.toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "jpeg", "jpg" -> PictureType.JPEG;
            case "png" -> PictureType.PNG;
            case "gif" -> PictureType.GIF;
            case "bmp" -> PictureType.BMP;
            case "tiff", "tif" -> PictureType.TIFF;
            case "svg+xml", "svg" -> PictureType.SVG;
            default -> PictureType.PNG;
        };
    }

    private void validatePositiveDimension(String fieldName, Number value) {
        if (value != null && value.doubleValue() <= 0) {
            throw new DocumentGenerationException(
                    "A dimensão '" + fieldName + "' da imagem deve ser um número positivo.");
        }
    }

    private Integer toInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String str && !str.isBlank()) {
            try {
                return Integer.parseInt(str.trim());
            } catch (NumberFormatException ex) {
                throw new DocumentGenerationException(
                        "Dimensão inteira inválida para imagem: '" + str + "'.", ex);
            }
        }
        return null;
    }

    private Double toDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String str && !str.isBlank()) {
            try {
                return Double.parseDouble(str.trim());
            } catch (NumberFormatException ex) {
                throw new DocumentGenerationException(
                        "Dimensão decimal inválida para imagem: '" + str + "'.", ex);
            }
        }
        return null;
    }

    private void applyPageBreakMarkers(XWPFDocument document) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            String text = paragraph.getText();
            if (text == null || !text.contains(PAGE_BREAK_MARKER)) {
                continue;
            }
            while (!paragraph.getRuns().isEmpty()) {
                paragraph.removeRun(0);
            }
            String trimmed = text.trim();
            if (PAGE_BREAK_MARKER.equals(trimmed)) {
                paragraph.createRun().addBreak(BreakType.PAGE);
                continue;
            }
            String[] parts = text.split(Pattern.quote(PAGE_BREAK_MARKER), -1);
            for (int i = 0; i < parts.length; i++) {
                if (!parts[i].isEmpty()) {
                    paragraph.createRun().setText(parts[i]);
                }
                if (i < parts.length - 1) {
                    paragraph.createRun().addBreak(BreakType.PAGE);
                }
            }
        }
    }

    private record TemplateInspection(
            List<TemplateVariable> variables,
            Set<String> imageTags,
            Set<String> bulletListTags,
            Map<String, List<TemplateVariable>> tableLoopTags
    ) {
    }
}
