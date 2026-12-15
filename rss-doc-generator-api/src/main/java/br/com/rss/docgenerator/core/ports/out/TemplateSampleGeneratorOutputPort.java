package br.com.rss.docgenerator.core.ports.out;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;

public interface TemplateSampleGeneratorOutputPort {

    byte[] generateSampleFile(TemplateType type);
}
