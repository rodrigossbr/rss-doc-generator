package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.rss.docgenerator.core.domain.SupportedDocumentType;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.util.List;
import org.junit.jupiter.api.Test;

class GetSupportedDocumentTypesUseCaseTest {

    private final GetSupportedDocumentTypesUseCase useCase = new GetSupportedDocumentTypesUseCase();

    @Test
    void shouldReturnAllSupportedDocumentTypesAndTheirOutputFormats() {
        List<SupportedDocumentType> types = useCase.execute();

        assertThat(types).extracting(SupportedDocumentType::type)
                .containsExactly(
                        TemplateType.DOCX,
                        TemplateType.XLSX,
                        TemplateType.HTML,
                        TemplateType.XML,
                        TemplateType.CSV,
                        TemplateType.TXT
                );

        SupportedDocumentType docx = types.getFirst();
        assertThat(docx.extension()).isEqualTo("docx");
        assertThat(docx.defaultOutputFormat()).isEqualTo(OutputFormat.DOCX);
        assertThat(docx.supportedOutputFormats()).containsExactly(OutputFormat.DOCX, OutputFormat.PDF);

        SupportedDocumentType html = types.get(2);
        assertThat(html.extension()).isEqualTo("html");
        assertThat(html.defaultOutputFormat()).isEqualTo(OutputFormat.HTML);
        assertThat(html.supportedOutputFormats()).containsExactly(OutputFormat.HTML);
    }
}
