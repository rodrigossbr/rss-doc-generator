package br.com.rss.docgenerator.core.ports.out;

import br.com.rss.docgenerator.core.domain.TemplateVariable;
import java.util.List;
import java.util.Map;

public interface ExcelTemplateEngineOutputPort {

    byte[] render(byte[] templateContent, Map<String, Object> data);

    List<TemplateVariable> extractVariables(byte[] templateContent);
}
