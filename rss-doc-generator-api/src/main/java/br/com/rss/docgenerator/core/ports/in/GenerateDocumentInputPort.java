package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.GeneratedDocument;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import java.util.Map;

public interface GenerateDocumentInputPort {

    GeneratedDocument execute(GenerateDocumentCommand command);

    record GenerateDocumentCommand(
            String templateId,
            String code,
            OutputFormat outputFormat,
            String outputFileName,
            Map<String, Object> data,
            boolean storeCopy
    ) {
    }
}
