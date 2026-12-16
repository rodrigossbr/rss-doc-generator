package br.com.rss.docgenerator.core.validator;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.IncompatibleOutputFormatException;
import br.com.rss.docgenerator.core.validator.OutputFormatValidator.OutputFormatValidationContext;
import java.util.List;
import java.util.stream.Collectors;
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
        List<OutputFormat> supported = templateType.supportedOutputFormats();
        if (!supported.contains(outputFormat)) {
            String allowed = supported.stream()
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            throw new IncompatibleOutputFormatException(
                    "Templates " + templateType.name() + " (." + templateType.getExtension()
                            + ") suportam apenas saída nos formatos: " + allowed + ".");
        }
    }

    public record OutputFormatValidationContext(
            TemplateType templateType,
            OutputFormat outputFormat
    ) {
    }
}
