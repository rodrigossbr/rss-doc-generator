package br.com.rss.docgenerator.adapters.out.engine;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import org.junit.jupiter.api.Test;

class TemplateSampleGeneratorAdapterTest {

    @Test
    void shouldRejectNonBinaryTemplateTypeForSampleFileGeneration() {
        TemplateSampleGeneratorAdapter adapter = new TemplateSampleGeneratorAdapter();

        assertThatThrownBy(() -> adapter.generateSampleFile(TemplateType.HTML))
                .isInstanceOf(DocumentGenerationException.class)
                .hasMessageContaining("HTML");
    }
}
