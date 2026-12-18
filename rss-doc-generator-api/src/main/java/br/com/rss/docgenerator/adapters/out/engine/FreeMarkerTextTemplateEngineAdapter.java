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
import tools.jackson.databind.json.JsonMapper;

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
    private static final Pattern IDENTIFIER_PATH_PATTERN =
            Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*(?:\\.[a-zA-Z_][a-zA-Z0-9_]*)*)\\b");

    private static final Set<String> FTL_KEYWORDS = Set.of(
            "true", "false", "null", "as", "in", "using", "gt", "lt", "gte", "lte",
            "and", "or", "not", "list", "if", "else", "elseif", "assign", "local"
    );

    private final Map<TemplateType, Configuration> configurations = new EnumMap<>(TemplateType.class);
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public FreeMarkerTextTemplateEngineAdapter() {
        configurations.put(TemplateType.HTML, buildConfiguration(HTMLOutputFormat.INSTANCE));
        configurations.put(TemplateType.XML, buildConfiguration(XMLOutputFormat.INSTANCE));
        Configuration jsonConfig = buildConfiguration(PlainTextOutputFormat.INSTANCE);
        jsonConfig.setNumberFormat("computer");
        jsonConfig.setBooleanFormat("c");
        configurations.put(TemplateType.JSON, jsonConfig);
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

            if (type == TemplateType.JSON) {
                validateRenderedJson(rendered);
            }

            return rendered.getBytes(StandardCharsets.UTF_8);
        } catch (DocumentGenerationException ex) {
            throw ex;
        } catch (IOException | TemplateException | RuntimeException ex) {
            throw new DocumentGenerationException(
                    "Falha ao processar o template " + type.name() + " (." + type.getExtension() + ").", ex);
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

        return parseVariablesFromSource(source);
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
        return parseVariablesFromSource(xmlSource);
    }

    private void validateRenderedJson(String rendered) {
        try {
            jsonMapper.readTree(rendered);
        } catch (RuntimeException ex) {
            throw new DocumentGenerationException(
                    "O template JSON produziu um documento JSON inválido: " + ex.getMessage(), ex);
        }
    }

    private List<TemplateVariable> parseVariablesFromSource(String source) {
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
                rootVariables);

        collectExpressions(
                FTL_IF_PATTERN.matcher(withoutComments),
                loopVarToCollection,
                collectionFields,
                localVariables,
                rootVariables);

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

    private void collectExpressions(
            Matcher expressionMatcher,
            Map<String, String> loopVarToCollection,
            Map<String, Map<String, VariableKind>> collectionFields,
            Set<String> localVariables,
            Map<String, VariableKind> rootVariables) {

        while (expressionMatcher.find()) {
            String rawExpression = expressionMatcher.group(1).trim();
            boolean isImage = rawExpression.startsWith("@");
            VariableKind kind = isImage ? VariableKind.IMAGE : VariableKind.TEXT;
            String exprBody = isImage ? rawExpression.substring(1) : rawExpression;

            String cleaned = QUOTED_LITERAL_PATTERN.matcher(exprBody).replaceAll(" ");
            cleaned = BUILTIN_PATTERN.matcher(cleaned).replaceAll(" ");

            Matcher idMatcher = IDENTIFIER_PATH_PATTERN.matcher(cleaned);
            while (idMatcher.find()) {
                String path = idMatcher.group(1);
                if (FTL_KEYWORDS.contains(path) || localVariables.contains(path)) {
                    continue;
                }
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
                                .merge(field, kind, (oldVal, newVal) ->
                                        oldVal == VariableKind.IMAGE ? oldVal : newVal);
                    } else {
                        rootVariables.merge(path, kind, (oldVal, newVal) ->
                                oldVal == VariableKind.IMAGE ? oldVal : newVal);
                    }
                } else if (!loopVarToCollection.containsKey(path)) {
                    rootVariables.merge(path, kind, (oldVal, newVal) ->
                            oldVal == VariableKind.IMAGE ? oldVal : newVal);
                }
            }
        }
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
