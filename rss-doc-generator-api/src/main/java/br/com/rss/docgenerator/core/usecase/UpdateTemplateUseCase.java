package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.in.UpdateTemplateInputPort;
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
public class UpdateTemplateUseCase implements UpdateTemplateInputPort {

    private final TemplatePersistenceOutputPort persistencePort;
    private final WordTemplateEngineOutputPort wordEnginePort;
    private final ExcelTemplateEngineOutputPort excelEnginePort;
    private final OpenDocumentTemplateEngineOutputPort openDocumentEnginePort;
    private final TextTemplateEngineOutputPort textEnginePort;
    private final Validator<TemplateFileValidationContext> templateFileValidator;
    private final AuditLogRecorder auditLogRecorder;

    @Override
    public DocumentTemplate execute(UpdateTemplateCommand command) {
        DocumentTemplate existing = persistencePort.findById(command.id())
                .orElseThrow(() -> new TemplateNotFoundException(
                        "Template não encontrado para o ID: " + command.id()));

        String normalizedCode = resolveCode(command.code(), existing.getCode());
        if (!normalizedCode.equals(existing.getCode()) && persistencePort.existsByCode(normalizedCode)) {
            throw new TemplateAlreadyExistsException(
                    "Já existe um template cadastrado com o código '" + normalizedCode + "'.");
        }

        DocumentTemplate.DocumentTemplateBuilder builder = existing.toBuilder()
                .code(normalizedCode)
                .name(command.name().trim())
                .description(command.description() != null ? command.description().trim() : null);

        byte[] newFileContent = null;
        if (command.content() != null && command.content().length > 0) {
            templateFileValidator.validate(new TemplateFileValidationContext(
                    command.originalFileName(),
                    command.content()));

            TemplateType newType = resolveTemplateType(command.originalFileName());
            List<TemplateVariable> extractedVariables = extractVariables(newType, command.content());

            builder.type(newType)
                    .originalFileName(command.originalFileName())
                    .contentType(newType.getMediaType())
                    .size(command.content().length)
                    .variables(extractedVariables);

            newFileContent = command.content();
        }

        DocumentTemplate updated = persistencePort.update(builder.build(), newFileContent);
        auditLogRecorder.recordTemplateEvent(AuditEventType.TEMPLATE_UPDATED, updated);
        return updated;
    }

    private String resolveCode(String requestedCode, String currentCode) {
        if (requestedCode == null || requestedCode.isBlank()) {
            return currentCode;
        }
        return TemplateCodeNormalizer.normalize(requestedCode);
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
}
