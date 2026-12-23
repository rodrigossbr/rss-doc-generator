package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import br.com.rss.docgenerator.core.ports.in.UploadTemplateInputPort;
import br.com.rss.docgenerator.core.ports.out.ExcelTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.OpenDocumentTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import br.com.rss.docgenerator.core.ports.out.TextTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.WordTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.validator.TemplateCodeNormalizer;
import br.com.rss.docgenerator.core.validator.TemplateFileValidator.TemplateFileValidationContext;
import br.com.rss.docgenerator.core.validator.Validator;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UploadTemplateUseCase implements UploadTemplateInputPort {

    private final TemplatePersistenceOutputPort persistencePort;
    private final WordTemplateEngineOutputPort wordEnginePort;
    private final ExcelTemplateEngineOutputPort excelEnginePort;
    private final OpenDocumentTemplateEngineOutputPort openDocumentEnginePort;
    private final TextTemplateEngineOutputPort textEnginePort;
    private final Validator<TemplateFileValidationContext> templateFileValidator;
    private final AuditLogRecorder auditLogRecorder;

    @Override
    public DocumentTemplate execute(UploadTemplateCommand command) {
        templateFileValidator.validate(new TemplateFileValidationContext(
                command.originalFileName(),
                command.content()));

        TemplateType type = resolveTemplateType(command.originalFileName());
        String normalizedCode = normalizeCode(command.code(), command.name());

        if (persistencePort.existsByCode(normalizedCode)) {
            throw new TemplateAlreadyExistsException(
                    "Já existe um template cadastrado com o código '" + normalizedCode + "'.");
        }

        List<TemplateVariable> extractedVariables = extractVariables(type, command.content());

        DocumentTemplate template = DocumentTemplate.builder()
                .code(normalizedCode)
                .name(command.name().trim())
                .description(command.description() != null ? command.description().trim() : null)
                .type(type)
                .originalFileName(command.originalFileName())
                .contentType(type.getMediaType())
                .size(command.content().length)
                .variables(extractedVariables)
                .build();

        DocumentTemplate saved = persistencePort.save(template, command.content());
        auditLogRecorder.recordTemplateEvent(AuditEventType.TEMPLATE_CREATED, saved);
        return saved;
    }

    private TemplateType resolveTemplateType(String fileName) {
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        return TemplateType.fromExtension(ext).orElseThrow();
    }

    private List<TemplateVariable> extractVariables(TemplateType type, byte[] content) {
        return switch (type) {
            case DOCX -> wordEnginePort.extractVariables(content);
            case XLSX -> excelEnginePort.extractVariables(content);
            case ODT, ODS -> openDocumentEnginePort.extractVariables(type, content);
            case HTML, XML, CSV, TXT -> textEnginePort.extractVariables(type, content);
        };
    }

    private String normalizeCode(String code, String name) {
        String source = (code != null && !code.isBlank()) ? code : name;
        return TemplateCodeNormalizer.normalize(source);
    }
}
