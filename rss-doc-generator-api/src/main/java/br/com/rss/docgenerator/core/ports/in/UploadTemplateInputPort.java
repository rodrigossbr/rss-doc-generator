package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;

public interface UploadTemplateInputPort {

    DocumentTemplate execute(UploadTemplateCommand command);

    record UploadTemplateCommand(
            String code,
            String name,
            String description,
            String originalFileName,
            String contentType,
            byte[] content
    ) {
    }
}
