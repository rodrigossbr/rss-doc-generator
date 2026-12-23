package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.ports.out.TextTemplateEngineOutputPort;
import freemarker.core.HTMLOutputFormat;
import freemarker.core.OutputFormat;
import freemarker.core.PlainTextOutputFormat;
import freemarker.core.TemplateClassResolver;
import freemarker.core.XMLOutputFormat;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class FreeMarkerTextTemplateEngineAdapter implements TextTemplateEngineOutputPort {

    private static final Pattern FTL_COMMENT_PATTERN = Pattern.compile("<#--[\\s\\S]*?-->");
    private static final Pattern FTL_LIST_PATTERN = Pattern.compile(
            "<#list\\s+([a-zA-Z_][a-zA-Z0-9_.]*)\\s+as\\s+([a-zA-Z_][a-zA-Z0-9_]*)(?:\\s*,\\s*([a-zA-Z_][a-zA-Z0-9_]*))?");
    private static final Pattern FTL_ASSIGN_PATTERN = Pattern.compile(
            "<#(?:assign|local)\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s*=");
    private static final Pattern FTL_INTERPOLATION_PATTERN = Pattern.compile("\\$\\{([^}]+)}");
    private static final Pattern FTL_IF_PATTERN = Pattern.compile("<#(?:if|elseif)\\s+([^>]+)>");
    private static final Pattern QUOTED_LITERAL_PATTERN = Pattern.compile("\"[^\"]*\"|'[^']*'");
    private static final Pattern BUILTIN_PATTERN = Pattern.compile("\\?[a-zA-Z_][a-zA-Z0-9_.]*");
    private static final Pattern SIMPLE_BOOLEAN_OPERAND_PATTERN = Pattern.compile(
            "(?:!\\s*|(?i:not)\\s+)?([a-zA-Z_][a-zA-Z0-9_]*(?:\\.[a-zA-Z_][a-zA-Z0-9_]*)*)"
                    + "(?:\\s*!\\s*(?i:true|false))?");
    private static final Pattern IDENTIFIER_PATH_PATTERN =
            Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*(?:\\.[a-zA-Z_][a-zA-Z0-9_]*)*)\\b");
    private static final String PAGE_BREAK_MARKER = "[[PAGE_BREAK]]";
    private static final Pattern HTML_IMG_SRC_PATTERN = Pattern.compile(
            "<img\\b[^>]*\\bsrc\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern HTML_PAGE_BREAK_PARAGRAPH_PATTERN =
            Pattern.compile("<p\\b[^>]*>\\s*\\[\\[PAGE_BREAK]]\\s*</p>", Pattern.CASE_INSENSITIVE);
    private static final String HTML_PAGE_BREAK_ELEMENT =
            "<div style=\"page-break-before: always; break-before: page;\"></div>";

    private static final Set<String> FTL_KEYWORDS = Set.of(
            "true", "false", "null", "as", "in", "using", "gt", "lt", "gte", "lte",
            "and", "or", "not", "list", "if", "else", "elseif", "assign", "local"
    );

    private final Map<TemplateType, Configuration> configurations = new EnumMap<>(TemplateType.class);

    public FreeMarkerTextTemplateEngineAdapter() {
        configurations.put(TemplateType.HTML, buildConfiguration(HTMLOutputFormat.INSTANCE));
        configurations.put(TemplateType.XML, buildConfiguration(XMLOutputFormat.INSTANCE));
        configurations.put(TemplateType.CSV, buildConfiguration(PlainTextOutputFormat.INSTANCE));
        configurations.put(TemplateType.TXT, buildConfiguration(PlainTextOutputFormat.INSTANCE));
    }

    @Override
    public byte[] render(TemplateType type, byte[] templateContent, Map<String, Object> data) {
        Configuration config = getConfiguration(type);
        String source = new String(templateContent, StandardCharsets.UTF_8);
        Map<String, Object> model = data != null ? new HashMap<>(data) : new HashMap<>();

        try (StringWriter writer = new StringWriter()) {
            Template template = new Template("template." + type.getExtension(), new StringReader(source), config);
            template.process(model, writer);
            String rendered = writer.toString();

            if (type == TemplateType.HTML && rendered.contains(PAGE_BREAK_MARKER)) {
                rendered = applyHtmlPageBreakMarkers(rendered);
            }

            return rendered.getBytes(StandardCharsets.UTF_8);
        } catch (DocumentGenerationException ex) {
            throw ex;
        } catch (IOException | TemplateException | RuntimeException ex) {
            String message = "Falha ao processar o template " + type.name() + " (." + type.getExtension() + ").";
            if (ex instanceof TemplateException templateException) {
                String detail = templateException.getMessageWithoutStackTop();
                String summary = detail == null ? "" : String.join(" ", detail.lines()
                        .filter(line -> !line.isBlank())
                        .limit(2)
                        .map(String::trim)
                        .toList());
                if (!summary.isBlank()) {
                    message += " Causa: " + summary;
                }
            }
            throw new DocumentGenerationException(message, ex);
        }
    }

    @Override
    public List<TemplateVariable> extractVariables(TemplateType type, byte[] templateContent) {
        Configuration config = getConfiguration(type);
        String source = new String(templateContent, StandardCharsets.UTF_8);

        try {
            // Valida a sintaxe FreeMarker já no momento do upload
            new Template("validation." + type.getExtension(), new StringReader(source), config);
        } catch (IOException | RuntimeException ex) {
            throw new InvalidTemplateFileException(
                    "Sintaxe inválida no template " + type.name() + ": " + ex.getMessage());
        }

        return parseVariablesFromSource(source, type);
    }

    public List<TemplateVariable> extractVariablesFromXmlSource(String xmlSource, TemplateType ownerType) {
        Configuration xmlConfig = getConfiguration(TemplateType.XML);
        String sanitizedForSyntax = xmlSource.replaceAll("\\$\\{\\s*@([a-zA-Z_][a-zA-Z0-9_.]*)\\s*}", "\\${$1}");
        try {
            new Template("validation." + ownerType.getExtension() + ".xml",
                    new StringReader(sanitizedForSyntax), xmlConfig);
        } catch (IOException | RuntimeException ex) {
            throw new InvalidTemplateFileException(
                    "Sintaxe FreeMarker inválida no arquivo " + ownerType.name() + ": " + ex.getMessage());
        }
        return parseVariablesFromSource(xmlSource, ownerType);
    }

    private String applyHtmlPageBreakMarkers(String html) {
        String replaced = HTML_PAGE_BREAK_PARAGRAPH_PATTERN.matcher(html)
                .replaceAll(Matcher.quoteReplacement(HTML_PAGE_BREAK_ELEMENT));
        return replaced.replace(PAGE_BREAK_MARKER, HTML_PAGE_BREAK_ELEMENT);
    }

    private List<TemplateVariable> parseVariablesFromSource(String source, TemplateType type) {
        String withoutComments = FTL_COMMENT_PATTERN.matcher(source).replaceAll("");

        Map<String, String> loopVarToCollection = new LinkedHashMap<>();
        Map<String, Map<String, VariableKind>> collectionFields = new LinkedHashMap<>();
        Set<String> localVariables = new LinkedHashSet<>();
        Map<String, VariableKind> rootVariables = new LinkedHashMap<>();

        Matcher assignMatcher = FTL_ASSIGN_PATTERN.matcher(withoutComments);
        while (assignMatcher.find()) {
            localVariables.add(assignMatcher.group(1));
        }

        Matcher listMatcher = FTL_LIST_PATTERN.matcher(withoutComments);
        while (listMatcher.find()) {
            String collection = listMatcher.group(1);
            String firstVar = listMatcher.group(2);
            String secondVar = listMatcher.group(3);

            collectionFields.putIfAbsent(collection, new LinkedHashMap<>());
            loopVarToCollection.put(firstVar, collection);
            if (secondVar != null && !secondVar.isBlank()) {
                loopVarToCollection.put(secondVar, collection);
            }
        }

        collectExpressions(
                FTL_INTERPOLATION_PATTERN.matcher(withoutComments),
                loopVarToCollection,
                collectionFields,
                localVariables,
                rootVariables,
                false,
                false);

        collectExpressions(
                FTL_IF_PATTERN.matcher(withoutComments),
                loopVarToCollection,
                collectionFields,
                localVariables,
                rootVariables,
                true,
                false);

        if (type == TemplateType.HTML) {
            collectHtmlImageExpressions(
                    withoutComments,
                    loopVarToCollection,
                    collectionFields,
                    localVariables,
                    rootVariables);
        }

        Map<String, TemplateVariable> result = new LinkedHashMap<>();

        for (Map.Entry<String, VariableKind> entry : rootVariables.entrySet()) {
            if (!collectionFields.containsKey(entry.getKey())) {
                result.put(entry.getKey(), TemplateVariable.simple(entry.getKey(), entry.getValue()));
            }
        }

        for (Map.Entry<String, Map<String, VariableKind>> entry : collectionFields.entrySet()) {
            List<TemplateVariable> fields = entry.getValue().entrySet().stream()
                    .map(f -> TemplateVariable.simple(f.getKey(), f.getValue()))
                    .toList();
            result.put(entry.getKey(), new TemplateVariable(
                    entry.getKey(),
                    VariableKind.LIST,
                    true,
                    fields));
        }

        return List.copyOf(result.values());
    }

    private void collectHtmlImageExpressions(
            String htmlSource,
            Map<String, String> loopVarToCollection,
            Map<String, Map<String, VariableKind>> collectionFields,
            Set<String> localVariables,
            Map<String, VariableKind> rootVariables) {

        Matcher imgMatcher = HTML_IMG_SRC_PATTERN.matcher(htmlSource);
        while (imgMatcher.find()) {
            String srcValue = imgMatcher.group(1) != null ? imgMatcher.group(1) : imgMatcher.group(2);
            if (srcValue == null || !srcValue.contains("${")) {
                continue;
            }
            collectExpressions(
                    FTL_INTERPOLATION_PATTERN.matcher(srcValue),
                    loopVarToCollection,
                    collectionFields,
                    localVariables,
                    rootVariables,
                    false,
                    true);
        }
    }

    private void collectExpressions(
            Matcher expressionMatcher,
            Map<String, String> loopVarToCollection,
            Map<String, Map<String, VariableKind>> collectionFields,
            Set<String> localVariables,
            Map<String, VariableKind> rootVariables,
            boolean conditionExpression,
            boolean forceImage) {

        while (expressionMatcher.find()) {
            String rawExpression = expressionMatcher.group(1).trim();
            boolean isImage = forceImage || rawExpression.startsWith("@");
            VariableKind kind = isImage ? VariableKind.IMAGE : VariableKind.TEXT;
            String exprBody = rawExpression.startsWith("@") ? rawExpression.substring(1) : rawExpression;
            Set<String> booleanPaths = conditionExpression ? getBooleanVariablePaths(exprBody) : Set.of();

            String cleaned = QUOTED_LITERAL_PATTERN.matcher(exprBody).replaceAll(" ");
            cleaned = BUILTIN_PATTERN.matcher(cleaned).replaceAll(" ");

            Matcher idMatcher = IDENTIFIER_PATH_PATTERN.matcher(cleaned);
            while (idMatcher.find()) {
                String path = idMatcher.group(1);
                if (FTL_KEYWORDS.contains(path) || localVariables.contains(path)) {
                    continue;
                }
                VariableKind pathKind = booleanPaths.contains(path) ? VariableKind.SECTION : kind;
                int dotIdx = path.indexOf('.');
                if (dotIdx > 0) {
                    String root = path.substring(0, dotIdx);
                    String field = path.substring(dotIdx + 1);
                    if (localVariables.contains(root) || FTL_KEYWORDS.contains(root)) {
                        continue;
                    }
                    if (loopVarToCollection.containsKey(root)) {
                        String collectionName = loopVarToCollection.get(root);
                        collectionFields.computeIfAbsent(collectionName, k -> new LinkedHashMap<>())
                                .merge(field, pathKind, this::mergeVariableKind);
                    } else {
                        rootVariables.merge(path, pathKind, this::mergeVariableKind);
                    }
                } else if (!loopVarToCollection.containsKey(path)) {
                    rootVariables.merge(path, pathKind, this::mergeVariableKind);
                }
            }
        }
    }

    private Set<String> getBooleanVariablePaths(String expression) {
        Set<String> paths = new LinkedHashSet<>();
        collectBooleanVariablePaths(expression.trim(), paths);
        return paths;
    }

    private void collectBooleanVariablePaths(String expression, Set<String> paths) {
        String normalized = stripOuterParentheses(expression.trim());
        int operatorIndex = findTopLevelLogicalOperator(normalized);
        if (operatorIndex >= 0) {
            int operatorLength = logicalOperatorLength(normalized, operatorIndex);
            collectBooleanVariablePaths(normalized.substring(0, operatorIndex), paths);
            collectBooleanVariablePaths(normalized.substring(operatorIndex + operatorLength), paths);
            return;
        }

        Matcher matcher = SIMPLE_BOOLEAN_OPERAND_PATTERN.matcher(normalized);
        if (matcher.matches()) {
            paths.add(matcher.group(1));
        }
    }

    private String stripOuterParentheses(String expression) {
        while (expression.startsWith("(") && expression.endsWith(")")) {
            int depth = 0;
            boolean wrapsExpression = true;
            char quote = 0;
            for (int i = 0; i < expression.length(); i++) {
                char current = expression.charAt(i);
                if (quote != 0) {
                    if (current == quote && (i == 0 || expression.charAt(i - 1) != '\\')) {
                        quote = 0;
                    }
                    continue;
                }
                if (current == '\'' || current == '"') {
                    quote = current;
                } else if (current == '(') {
                    depth++;
                } else if (current == ')') {
                    depth--;
                    if (depth == 0 && i < expression.length() - 1) {
                        wrapsExpression = false;
                        break;
                    }
                }
            }
            if (!wrapsExpression) {
                break;
            }
            expression = expression.substring(1, expression.length() - 1).trim();
        }
        return expression;
    }

    private int findTopLevelLogicalOperator(String expression) {
        int depth = 0;
        char quote = 0;
        for (int i = 0; i < expression.length(); i++) {
            char current = expression.charAt(i);
            if (quote != 0) {
                if (current == quote && (i == 0 || expression.charAt(i - 1) != '\\')) {
                    quote = 0;
                }
                continue;
            }
            if (current == '\'' || current == '"') {
                quote = current;
            } else if (current == '(') {
                depth++;
            } else if (current == ')') {
                depth--;
            } else if (depth == 0 && (expression.startsWith("&&", i) || expression.startsWith("||", i))) {
                return i;
            } else if (depth == 0 && (matchesLogicalWord(expression, i, "and")
                    || matchesLogicalWord(expression, i, "or"))) {
                return i;
            }
        }
        return -1;
    }

    private boolean matchesLogicalWord(String expression, int index, String word) {
        int end = index + word.length();
        return expression.regionMatches(true, index, word, 0, word.length())
                && (index == 0 || !Character.isLetterOrDigit(expression.charAt(index - 1))
                        && expression.charAt(index - 1) != '_' && expression.charAt(index - 1) != '.')
                && (end == expression.length() || !Character.isLetterOrDigit(expression.charAt(end))
                        && expression.charAt(end) != '_' && expression.charAt(end) != '.');
    }

    private int logicalOperatorLength(String expression, int index) {
        if (expression.startsWith("&&", index) || expression.startsWith("||", index)) {
            return 2;
        }
        return expression.regionMatches(true, index, "and", 0, 3) ? 3 : 2;
    }

    private VariableKind mergeVariableKind(VariableKind oldKind, VariableKind newKind) {
        if (oldKind == VariableKind.IMAGE || newKind == VariableKind.IMAGE) {
            return VariableKind.IMAGE;
        }
        if (oldKind == VariableKind.SECTION || newKind == VariableKind.SECTION) {
            return VariableKind.SECTION;
        }
        return VariableKind.TEXT;
    }

    private Configuration getConfiguration(TemplateType type) {
        Configuration config = configurations.get(type);
        if (config == null) {
            throw new DocumentGenerationException("Tipo de template textual não suportado: " + type);
        }
        return config;
    }

    private Configuration buildConfiguration(OutputFormat outputFormat) {
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_34);
        cfg.setDefaultEncoding(StandardCharsets.UTF_8.name());
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        cfg.setLogTemplateExceptions(false);
        cfg.setWrapUncheckedExceptions(true);
        cfg.setOutputFormat(outputFormat);
        // Bloqueia ?new e ?api para prevenir Server-Side Template Injection (SSTI)
        cfg.setNewBuiltinClassResolver(TemplateClassResolver.ALLOWS_NOTHING_RESOLVER);
        cfg.setAPIBuiltinEnabled(false);
        return cfg;
    }
}
