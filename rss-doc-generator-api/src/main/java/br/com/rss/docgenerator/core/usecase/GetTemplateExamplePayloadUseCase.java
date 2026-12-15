package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateExamplePayload;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplePayloadInputPort;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import br.com.rss.docgenerator.core.validator.OutputFormatValidator.OutputFormatValidationContext;
import br.com.rss.docgenerator.core.validator.Validator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetTemplateExamplePayloadUseCase implements GetTemplateExamplePayloadInputPort {

    private final TemplatePersistenceOutputPort persistencePort;
    private final Validator<OutputFormatValidationContext> outputFormatValidator;

    @Override
    public TemplateExamplePayload findById(String id, OutputFormat outputFormat) {
        DocumentTemplate template = persistencePort.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException(
                        "Template não encontrado para o ID: " + id));
        return buildExamplePayload(template, outputFormat);
    }

    @Override
    public TemplateExamplePayload findByCode(String code, OutputFormat outputFormat) {
        String normalizedCode = code == null ? "" : code.trim().toLowerCase(Locale.ROOT);
        DocumentTemplate template = persistencePort.findByCode(normalizedCode)
                .orElseThrow(() -> new TemplateNotFoundException(
                        "Template não encontrado para o código: " + code));
        return buildExamplePayload(template, outputFormat);
    }

    private TemplateExamplePayload buildExamplePayload(DocumentTemplate template, OutputFormat requestedFormat) {
        OutputFormat effectiveFormat = requestedFormat != null
                ? requestedFormat
                : template.getType().defaultOutputFormat();

        outputFormatValidator.validate(new OutputFormatValidationContext(template.getType(), effectiveFormat));

        Map<String, Object> data = buildDataMap(template.getVariables());

        return new TemplateExamplePayload(
                template.getId(),
                template.getCode(),
                effectiveFormat,
                template.getCode(),
                false,
                data
        );
    }

    private Map<String, Object> buildDataMap(List<TemplateVariable> variables) {
        Map<String, Object> root = new LinkedHashMap<>();
        if (variables == null || variables.isEmpty()) {
            return root;
        }
        for (TemplateVariable variable : variables) {
            putNestedValue(root, variable.name(), buildExampleValue(variable));
        }
        return root;
    }

    private Object buildExampleValue(TemplateVariable variable) {
        return switch (variable.kind()) {
            case TEXT -> "Exemplo " + leafName(variable.name());
            case IMAGE -> buildImageExample();
            case LIST -> {
                if (!variable.fields().isEmpty()) {
                    yield List.of(buildDataMap(variable.fields()));
                }
                yield List.of("Item 1", "Item 2");
            }
            case SECTION -> {
                if (!variable.fields().isEmpty()) {
                    yield List.of(buildDataMap(variable.fields()));
                }
                yield true;
            }
            case TABLE -> {
                if (!variable.fields().isEmpty()) {
                    yield List.of(buildDataMap(variable.fields()));
                }
                Map<String, Object> sampleRow = new LinkedHashMap<>();
                sampleRow.put("coluna1", "Valor 1");
                sampleRow.put("coluna2", "Valor 2");
                yield List.of(sampleRow);
            }
        };
    }

    private Map<String, Object> buildImageExample() {
        Map<String, Object> image = new LinkedHashMap<>();
        image.put("base64", "data:image/png;base64,<BASE64_DA_IMAGEM>");
        image.put("width", 160);
        image.put("height", 60);
        return image;
    }

    @SuppressWarnings("unchecked")
    private void putNestedValue(Map<String, Object> target, String path, Object value) {
        if (path == null || path.isBlank()) {
            return;
        }
        String[] segments = path.split("\\.");
        Map<String, Object> current = target;
        for (int i = 0; i < segments.length - 1; i++) {
            String segment = segments[i];
            Object existing = current.get(segment);
            if (existing instanceof Map<?, ?> existingMap) {
                current = (Map<String, Object>) existingMap;
            } else {
                Map<String, Object> nested = new LinkedHashMap<>();
                current.put(segment, nested);
                current = nested;
            }
        }
        current.put(segments[segments.length - 1], value);
    }

    private String leafName(String path) {
        if (path == null) {
            return "valor";
        }
        int lastDot = path.lastIndexOf('.');
        return lastDot >= 0 ? path.substring(lastDot + 1) : path;
    }
}
