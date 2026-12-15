package br.com.rss.docgenerator.core.validator;

import br.com.rss.docgenerator.core.exception.BusinessException;
import br.com.rss.docgenerator.core.ports.in.GenerateDocumentInputPort.GenerateDocumentCommand;
import org.springframework.stereotype.Component;

@Component
public class GenerateDocumentCommandValidator implements Validator<GenerateDocumentCommand> {

    @Override
    public void validate(GenerateDocumentCommand target) {
        boolean hasId = target.templateId() != null && !target.templateId().isBlank();
        boolean hasCode = target.code() != null && !target.code().isBlank();
        if (!hasId && !hasCode) {
            throw new BusinessException("Informe 'templateId' ou 'code' para gerar o documento.");
        }
    }
}
