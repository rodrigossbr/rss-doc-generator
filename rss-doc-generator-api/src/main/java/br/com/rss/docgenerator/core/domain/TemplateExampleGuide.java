package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.util.List;
import java.util.Map;

public record TemplateExampleGuide(
        TemplateType type,
        String engine,
        String fileName,
        String mediaType,
        String summary,
        List<SyntaxRule> syntaxRules,
        String sampleContent,
        Map<String, Object> sampleData
) {

    public record SyntaxRule(
            String syntax,
            String description
    ) {
    }
}
