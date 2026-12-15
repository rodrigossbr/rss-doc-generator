package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;

public interface UpdateTemplateInputPort {

    DocumentTemplate execute(UpdateTemplateCommand command);

    record UpdateTemplateCommand(
            String id,
            String code,
            String name,
            String description,
            String originalFileName,
            byte[] content
    ) {
    }
}
