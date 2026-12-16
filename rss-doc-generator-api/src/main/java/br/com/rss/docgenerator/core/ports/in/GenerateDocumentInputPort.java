package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.GeneratedDocument;
import br.com.rss.docgenerator.core.domain.enums.LineEnding;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TextEncoding;
import java.util.Map;

public interface GenerateDocumentInputPort {

    GeneratedDocument execute(GenerateDocumentCommand command);

    record GenerateDocumentCommand(
            String templateId,
            String code,
            OutputFormat outputFormat,
            String outputFileName,
            Map<String, Object> data,
            boolean storeCopy,
            boolean pdfUa,
            TextEncoding charset,
            LineEnding lineEnding
    ) {

        public GenerateDocumentCommand(
                String templateId,
                String code,
                OutputFormat outputFormat,
                String outputFileName,
                Map<String, Object> data,
                boolean storeCopy) {
            this(templateId, code, outputFormat, outputFileName, data, storeCopy, false, null, null);
        }
    }
}
