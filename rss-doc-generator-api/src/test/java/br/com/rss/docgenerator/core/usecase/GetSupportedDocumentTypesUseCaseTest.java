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
                        TemplateType.ODT,
                        TemplateType.XLSX,
                        TemplateType.ODS,
                        TemplateType.HTML,
                        TemplateType.XML,
                        TemplateType.JSON,
                        TemplateType.CSV,
                        TemplateType.TXT
                );

        SupportedDocumentType docx = types.getFirst();
        assertThat(docx.extension()).isEqualTo("docx");
        assertThat(docx.defaultOutputFormat()).isEqualTo(OutputFormat.DOCX);
        assertThat(docx.supportedOutputFormats())
                .containsExactly(OutputFormat.DOCX, OutputFormat.PDF, OutputFormat.PDFA);

        SupportedDocumentType odt = types.get(1);
        assertThat(odt.extension()).isEqualTo("odt");
        assertThat(odt.defaultOutputFormat()).isEqualTo(OutputFormat.ODT);
        assertThat(odt.supportedOutputFormats())
                .containsExactly(OutputFormat.ODT, OutputFormat.PDF, OutputFormat.PDFA);

        SupportedDocumentType html = types.get(4);
        assertThat(html.extension()).isEqualTo("html");
        assertThat(html.defaultOutputFormat()).isEqualTo(OutputFormat.HTML);
        assertThat(html.supportedOutputFormats())
                .containsExactly(OutputFormat.HTML, OutputFormat.PDF, OutputFormat.PDFA);

        SupportedDocumentType json = types.get(6);
        assertThat(json.extension()).isEqualTo("json");
        assertThat(json.defaultOutputFormat()).isEqualTo(OutputFormat.JSON);
        assertThat(json.supportedOutputFormats()).containsExactly(OutputFormat.JSON);
    }
}
