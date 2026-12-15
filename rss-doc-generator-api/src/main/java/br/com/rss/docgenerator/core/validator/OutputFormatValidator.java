package br.com.rss.docgenerator.core.validator;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.IncompatibleOutputFormatException;
import br.com.rss.docgenerator.core.validator.OutputFormatValidator.OutputFormatValidationContext;
import org.springframework.stereotype.Component;

@Component
public class OutputFormatValidator implements Validator<OutputFormatValidationContext> {

    @Override
    public void validate(OutputFormatValidationContext target) {
        OutputFormat outputFormat = target.outputFormat();
        if (outputFormat == null) {
            return;
        }

        TemplateType templateType = target.templateType();
        if (templateType == TemplateType.DOCX) {
            if (outputFormat != OutputFormat.DOCX && outputFormat != OutputFormat.PDF) {
                throw new IncompatibleOutputFormatException(
                        "Templates Word (.docx) suportam apenas saída nos formatos DOCX ou PDF.");
            }
            return;
        }

        if (outputFormat == OutputFormat.PDF) {
            throw new IncompatibleOutputFormatException(
                    "Arquivos PDF só podem ser gerados a partir de templates Word (.docx).");
        }

        if (outputFormat != templateType.defaultOutputFormat()) {
            throw new IncompatibleOutputFormatException(
                    "Templates " + templateType.name() + " (." + templateType.getExtension()
                            + ") suportam apenas saída no formato " + templateType.defaultOutputFormat().name() + ".");
        }
    }

    public record OutputFormatValidationContext(
            TemplateType templateType,
            OutputFormat outputFormat
    ) {
    }
}
