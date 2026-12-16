package br.com.rss.docgenerator.adapters.out.engine;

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
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder;
import org.springframework.stereotype.Component;

@Component
public class JxlsExcelTemplateEngineAdapter implements ExcelTemplateEngineOutputPort {

    private static final Pattern JX_EACH_PATTERN = Pattern.compile("jx:each\\s*\\(([^)]*)\\)");
    private static final Pattern ATTR_ITEMS_PATTERN = Pattern.compile("items\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern ATTR_VAR_PATTERN = Pattern.compile("var\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern ATTR_MULTISHEET_PATTERN = Pattern.compile("multisheet\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern JEXL_EXPRESSION_PATTERN = Pattern.compile("\\$\\{([^}]+)}");
    private static final Pattern IDENTIFIER_PATH_PATTERN =
            Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*(?:\\.[a-zA-Z_][a-zA-Z0-9_]*)*)\\b");

    private static final Set<String> JEXL_KEYWORDS = Set.of(
            "true", "false", "null", "empty", "new", "and", "or", "not", "eq", "ne", "lt", "gt", "le", "ge", "mod", "div"
    );

    @Override
    public byte[] render(byte[] templateContent, Map<String, Object> data) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(templateContent);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Map<String, Object> mutableData = data != null ? new HashMap<>(data) : new HashMap<>();
            JxlsPoiTemplateFillerBuilder.newInstance()
                    .withTemplate(inputStream)
                    .buildAndFill(mutableData, () -> outputStream);

            return outputStream.toByteArray();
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
            Map<String, Set<String>> collectionFields = new LinkedHashMap<>();
            Set<String> multisheetCollections = new LinkedHashSet<>();
            Set<String> rootTextVariables = new LinkedHashSet<>();

            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                collectLoopDefinitions(sheet, loopVarToCollection, collectionFields, multisheetCollections);
            }

            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                collectCellExpressions(sheet, loopVarToCollection, collectionFields, rootTextVariables);
            }

            Map<String, TemplateVariable> result = new LinkedHashMap<>();

            for (String rootVar : rootTextVariables) {
                if (!collectionFields.containsKey(rootVar) && !multisheetCollections.contains(rootVar)) {
                    result.put(rootVar, TemplateVariable.simple(rootVar, VariableKind.TEXT));
                }
            }

            for (Map.Entry<String, Set<String>> entry : collectionFields.entrySet()) {
                List<TemplateVariable> fields = entry.getValue().stream()
                        .map(fieldName -> TemplateVariable.simple(fieldName, VariableKind.TEXT))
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

    private void collectLoopDefinitions(
            Sheet sheet,
            Map<String, String> loopVarToCollection,
            Map<String, Set<String>> collectionFields,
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
                        collectionFields.putIfAbsent(items, new LinkedHashSet<>());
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
            Map<String, Set<String>> collectionFields,
            Set<String> rootTextVariables) {

        for (Row row : sheet) {
            for (Cell cell : row) {
                String text = readCellText(cell);
                if (text == null || !text.contains("${")) {
                    continue;
                }
                Matcher exprMatcher = JEXL_EXPRESSION_PATTERN.matcher(text);
                while (exprMatcher.find()) {
                    String expression = exprMatcher.group(1);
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
                                collectionFields.computeIfAbsent(collectionName, k -> new LinkedHashSet<>())
                                        .add(field);
                            } else {
                                rootTextVariables.add(path);
                            }
                        } else if (!loopVarToCollection.containsKey(path)) {
                            rootTextVariables.add(path);
                        }
                    }
                }
            }
        }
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
}
