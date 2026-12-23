package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.adapters.out.engine.Base64ImageCodec.DecodedImage;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.ports.out.ExcelTemplateEngineOutputPort;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder;
import org.springframework.stereotype.Component;

@Component
public class JxlsExcelTemplateEngineAdapter implements ExcelTemplateEngineOutputPort {

    private static final String IMAGE_HELPER_KEY = "__rssImg";
    private static final String IMAGE_TOKEN_PREFIX = "__RSS_XLSX_IMG_";
    private static final String IMAGE_TOKEN_SUFFIX = "__";
    private static final int IMAGE_PADDING_PX = 6;
    private static final int MIN_COL_EXTRA_PX = 16;
    private static final double CHAR_WIDTH_PX = 7.0;

    private static final Pattern JX_EACH_PATTERN = Pattern.compile("jx:each\\s*\\(([^)]*)\\)");
    private static final Pattern ATTR_ITEMS_PATTERN = Pattern.compile("items\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern ATTR_VAR_PATTERN = Pattern.compile("var\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern ATTR_MULTISHEET_PATTERN = Pattern.compile("multisheet\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern JEXL_EXPRESSION_PATTERN = Pattern.compile("\\$\\{([^}]+)}");
    private static final Pattern IMAGE_PLACEHOLDER_PATTERN =
            Pattern.compile("^\\s*\\$\\{\\s*@([a-zA-Z_][a-zA-Z0-9_.]*)\\s*}\\s*$");
    private static final Pattern IDENTIFIER_PATH_PATTERN =
            Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*(?:\\.[a-zA-Z_][a-zA-Z0-9_]*)*)\\b");

    private static final Set<String> JEXL_KEYWORDS = Set.of(
            "true", "false", "null", "empty", "new", "and", "or", "not", "eq", "ne", "lt", "gt", "le", "ge", "mod", "div"
    );

    @Override
    public byte[] render(byte[] templateContent, Map<String, Object> data) {
        try {
            byte[] preparedTemplate = preprocessImagePlaceholders(templateContent);
            ExcelImageRegistry imageRegistry = new ExcelImageRegistry();

            Map<String, Object> mutableData = data != null ? new HashMap<>(data) : new HashMap<>();
            mutableData.put(IMAGE_HELPER_KEY, imageRegistry);

            byte[] filledBytes;
            try (ByteArrayInputStream inputStream = new ByteArrayInputStream(preparedTemplate);
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                JxlsPoiTemplateFillerBuilder.newInstance()
                        .withTemplate(inputStream)
                        .buildAndFill(mutableData, () -> outputStream);
                filledBytes = outputStream.toByteArray();
            }

            imageRegistry.rethrowIfFailed();
            if (imageRegistry.isEmpty()) {
                return filledBytes;
            }
            return embedRegisteredImages(filledBytes, imageRegistry);
        } catch (DocumentGenerationException ex) {
            throw ex;
        } catch (IOException | RuntimeException ex) {
            throw new DocumentGenerationException("Falha ao processar o template Excel (.xlsx).", ex);
        }
    }

    @Override
    public List<TemplateVariable> extractVariables(byte[] templateContent) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(templateContent);
                XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {

            // Mapeia nome da variável de iteração (var="item") -> nome da coleção (items="itens")
            Map<String, String> loopVarToCollection = new LinkedHashMap<>();
            Map<String, Map<String, VariableKind>> collectionFields = new LinkedHashMap<>();
            Set<String> multisheetCollections = new LinkedHashSet<>();
            Map<String, VariableKind> rootVariables = new LinkedHashMap<>();

            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                collectLoopDefinitions(sheet, loopVarToCollection, collectionFields, multisheetCollections);
            }

            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                collectCellExpressions(sheet, loopVarToCollection, collectionFields, rootVariables);
            }

            Map<String, TemplateVariable> result = new LinkedHashMap<>();

            for (Map.Entry<String, VariableKind> entry : rootVariables.entrySet()) {
                String rootVar = entry.getKey();
                if (!collectionFields.containsKey(rootVar) && !multisheetCollections.contains(rootVar)) {
                    result.put(rootVar, TemplateVariable.simple(rootVar, entry.getValue()));
                }
            }

            for (Map.Entry<String, Map<String, VariableKind>> entry : collectionFields.entrySet()) {
                List<TemplateVariable> fields = entry.getValue().entrySet().stream()
                        .map(field -> TemplateVariable.simple(field.getKey(), field.getValue()))
                        .toList();
                result.put(entry.getKey(), new TemplateVariable(
                        entry.getKey(),
                        VariableKind.LIST,
                        true,
                        fields));
            }

            for (String multiSheetVar : multisheetCollections) {
                result.putIfAbsent(multiSheetVar, new TemplateVariable(
                        multiSheetVar,
                        VariableKind.LIST,
                        true,
                        List.of()));
            }

            return List.copyOf(result.values());
        } catch (IOException | RuntimeException ex) {
            throw new InvalidTemplateFileException(
                    "Não foi possível analisar as variáveis do template Excel (.xlsx): " + ex.getMessage());
        }
    }

    private byte[] preprocessImagePlaceholders(byte[] templateContent) throws IOException {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(templateContent);
                XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {

            boolean modified = false;
            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                for (Row row : sheet) {
                    for (Cell cell : row) {
                        if (cell.getCellType() != CellType.STRING) {
                            continue;
                        }
                        String value = cell.getStringCellValue();
                        if (value == null || !value.contains("@")) {
                            continue;
                        }
                        Matcher matcher = IMAGE_PLACEHOLDER_PATTERN.matcher(value);
                        if (!matcher.matches()) {
                            continue;
                        }
                        String replaced = "${" + IMAGE_HELPER_KEY + ".embed(" + matcher.group(1) + ")}";
                        cell.setCellValue(replaced);
                        modified = true;
                    }
                }
            }

            if (!modified) {
                return templateContent;
            }
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                workbook.write(out);
                return out.toByteArray();
            }
        }
    }

    private byte[] embedRegisteredImages(byte[] xlsxBytes, ExcelImageRegistry registry) throws IOException {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(xlsxBytes);
                XSSFWorkbook workbook = new XSSFWorkbook(inputStream);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            CreationHelper helper = workbook.getCreationHelper();
            Map<String, Integer> pictureIdxCache = new HashMap<>();

            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                Drawing<?> drawing = null;
                for (Row row : sheet) {
                    for (Cell cell : row) {
                        if (cell.getCellType() != CellType.STRING) {
                            continue;
                        }
                        String cellText = cell.getStringCellValue();
                        if (cellText == null || !cellText.contains(IMAGE_TOKEN_PREFIX)) {
                            continue;
                        }
                        DecodedImage decoded = registry.get(cellText.trim());
                        if (decoded == null) {
                            continue;
                        }

                        cell.setBlank();
                        int colIndex = cell.getColumnIndex();
                        int rowIndex = row.getRowNum();

                        float requiredHeightPt = (float) ((decoded.targetHeightPx() + IMAGE_PADDING_PX * 2) * 0.75);
                        if (row.getHeightInPoints() < requiredHeightPt) {
                            row.setHeightInPoints(requiredHeightPt);
                        }

                        int requiredColWidthUnits = (int) Math.ceil(
                                ((decoded.targetWidthPx() + MIN_COL_EXTRA_PX) / CHAR_WIDTH_PX) * 256.0);
                        if (sheet.getColumnWidth(colIndex) < requiredColWidthUnits) {
                            sheet.setColumnWidth(colIndex, Math.min(255 * 256, requiredColWidthUnits));
                        }

                        int pictureIdx = pictureIdxCache.computeIfAbsent(
                                cellText.trim(),
                                ignored -> workbook.addPicture(decoded.bytes(), decoded.poiPictureType()));

                        if (drawing == null) {
                            drawing = sheet.createDrawingPatriarch();
                        }

                        int padEmu = Units.pixelToEMU(IMAGE_PADDING_PX);
                        int widthEmu = Units.pixelToEMU(decoded.targetWidthPx());
                        int heightEmu = Units.pixelToEMU(decoded.targetHeightPx());

                        ClientAnchor anchor = helper.createClientAnchor();
                        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);
                        anchor.setCol1(colIndex);
                        anchor.setRow1(rowIndex);
                        anchor.setDx1(padEmu);
                        anchor.setDy1(padEmu);
                        anchor.setCol2(colIndex);
                        anchor.setRow2(rowIndex);
                        anchor.setDx2(padEmu + widthEmu);
                        anchor.setDy2(padEmu + heightEmu);

                        drawing.createPicture(anchor, pictureIdx);
                    }
                }
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private void collectLoopDefinitions(
            Sheet sheet,
            Map<String, String> loopVarToCollection,
            Map<String, Map<String, VariableKind>> collectionFields,
            Set<String> multisheetCollections) {

        for (Row row : sheet) {
            for (Cell cell : row) {
                Comment comment = cell.getCellComment();
                if (comment == null || comment.getString() == null) {
                    continue;
                }
                String commentText = comment.getString().getString();
                Matcher eachMatcher = JX_EACH_PATTERN.matcher(commentText);
                while (eachMatcher.find()) {
                    String args = eachMatcher.group(1);
                    String items = extractAttribute(ATTR_ITEMS_PATTERN, args);
                    String var = extractAttribute(ATTR_VAR_PATTERN, args);
                    String multisheet = extractAttribute(ATTR_MULTISHEET_PATTERN, args);

                    if (items != null && !items.isBlank()) {
                        collectionFields.putIfAbsent(items, new LinkedHashMap<>());
                        if (var != null && !var.isBlank()) {
                            loopVarToCollection.put(var, items);
                        }
                    }
                    if (multisheet != null && !multisheet.isBlank()) {
                        multisheetCollections.add(multisheet);
                    }
                }
            }
        }
    }

    private void collectCellExpressions(
            Sheet sheet,
            Map<String, String> loopVarToCollection,
            Map<String, Map<String, VariableKind>> collectionFields,
            Map<String, VariableKind> rootVariables) {

        for (Row row : sheet) {
            for (Cell cell : row) {
                String text = readCellText(cell);
                if (text == null || !text.contains("${")) {
                    continue;
                }
                Matcher exprMatcher = JEXL_EXPRESSION_PATTERN.matcher(text);
                while (exprMatcher.find()) {
                    String rawExpression = exprMatcher.group(1).trim();
                    boolean isImage = rawExpression.startsWith("@");
                    VariableKind kind = isImage ? VariableKind.IMAGE : VariableKind.TEXT;
                    String expression = isImage ? rawExpression.substring(1) : rawExpression;

                    Matcher idMatcher = IDENTIFIER_PATH_PATTERN.matcher(expression);
                    while (idMatcher.find()) {
                        String path = idMatcher.group(1);
                        if (JEXL_KEYWORDS.contains(path)) {
                            continue;
                        }
                        int dotIdx = path.indexOf('.');
                        if (dotIdx > 0) {
                            String root = path.substring(0, dotIdx);
                            String field = path.substring(dotIdx + 1);
                            if (loopVarToCollection.containsKey(root)) {
                                String collectionName = loopVarToCollection.get(root);
                                collectionFields.computeIfAbsent(collectionName, k -> new LinkedHashMap<>())
                                        .merge(field, kind, this::mergeVariableKind);
                            } else {
                                rootVariables.merge(path, kind, this::mergeVariableKind);
                            }
                        } else if (!loopVarToCollection.containsKey(path)) {
                            rootVariables.merge(path, kind, this::mergeVariableKind);
                        }
                    }
                }
            }
        }
    }

    private VariableKind mergeVariableKind(VariableKind existing, VariableKind incoming) {
        return existing == VariableKind.IMAGE || incoming == VariableKind.IMAGE
                ? VariableKind.IMAGE
                : VariableKind.TEXT;
    }

    private String readCellText(Cell cell) {
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        }
        if (cell.getCellType() == CellType.FORMULA) {
            return cell.getCellFormula();
        }
        return null;
    }

    private String extractAttribute(Pattern pattern, String input) {
        Matcher matcher = pattern.matcher(input);
        return matcher.find() ? matcher.group(1).trim() : null;
    }

    public static final class ExcelImageRegistry {

        private final AtomicInteger sequence = new AtomicInteger(1);
        private final Map<String, DecodedImage> images = new LinkedHashMap<>();
        private DocumentGenerationException firstError;

        public String embed(Object value) {
            try {
                Optional<DecodedImage> decoded = Base64ImageCodec.decode(value);
                if (decoded.isEmpty()) {
                    return "";
                }
                String token = IMAGE_TOKEN_PREFIX + sequence.getAndIncrement() + IMAGE_TOKEN_SUFFIX;
                images.put(token, decoded.get());
                return token;
            } catch (DocumentGenerationException ex) {
                if (firstError == null) {
                    firstError = ex;
                }
                throw ex;
            }
        }

        void rethrowIfFailed() {
            if (firstError != null) {
                throw firstError;
            }
        }

        boolean isEmpty() {
            return images.isEmpty();
        }

        DecodedImage get(String token) {
            return images.get(token);
        }
    }
}
