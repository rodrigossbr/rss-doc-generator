package br.com.rss.docgenerator.core.ports.out;

import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.util.List;
import java.util.Map;

public interface OpenDocumentTemplateEngineOutputPort {

    byte[] render(TemplateType type, byte[] templateContent, Map<String, Object> data);

    List<TemplateVariable> extractVariables(TemplateType type, byte[] templateContent);
}
