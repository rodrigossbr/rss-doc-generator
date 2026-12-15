package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.TemplateExamplePayload;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;

public interface GetTemplateExamplePayloadInputPort {

    TemplateExamplePayload findById(String id, OutputFormat outputFormat);

    TemplateExamplePayload findByCode(String code, OutputFormat outputFormat);
}
