package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.TemplateExampleFile;
import br.com.rss.docgenerator.core.domain.TemplateExampleGuide;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.util.List;

public interface GetTemplateExamplesInputPort {

    List<TemplateExampleGuide> findAll();

    TemplateExampleGuide findByType(TemplateType type);

    TemplateExampleFile downloadByType(TemplateType type);
}
