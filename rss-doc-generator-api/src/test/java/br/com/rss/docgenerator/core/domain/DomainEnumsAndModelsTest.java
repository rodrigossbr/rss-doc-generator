package br.com.rss.docgenerator.core.domain;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.rss.docgenerator.adapters.in.rest.request.GenerateDocumentRequest;
import br.com.rss.docgenerator.core.domain.enums.LineEnding;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TextEncoding;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DomainEnumsAndModelsTest {

    @Test
    void shouldNormalizeLineEndingsAndEncodeTextEncodings() {
        assertThat(LineEnding.LF.normalize(null)).isNull();
        assertThat(LineEnding.LF.normalize("a\r\nb\rc")).isEqualTo("a\nb\nc");
        assertThat(LineEnding.CRLF.normalize("a\r\nb\nc")).isEqualTo("a\r\nb\r\nc");

        assertThat(TextEncoding.UTF_8.encode("Olá")).isEqualTo("Olá".getBytes(StandardCharsets.UTF_8));
        assertThat(TextEncoding.UTF_8_BOM.encode("A")).containsExactly((byte) 0xEF, (byte) 0xBB, (byte) 0xBF, 'A');
        assertThat(TextEncoding.ISO_8859_1.encode("Olá")).isEqualTo("Olá".getBytes(StandardCharsets.ISO_8859_1));
        assertThat(TextEncoding.WINDOWS_1252.encode("Olá")).isNotEmpty();
    }

    @Test
    void shouldResolveMediaTypesTemplateVariablesAndRequestIdentifiers() {
        assertThat(OutputFormat.PDF.mediaTypeWithCharset(TextEncoding.ISO_8859_1)).isEqualTo("application/pdf");
        assertThat(OutputFormat.CSV.mediaTypeWithCharset(null)).isEqualTo("text/csv; charset=UTF-8");
        assertThat(OutputFormat.TXT.mediaTypeWithCharset(TextEncoding.WINDOWS_1252))
                .isEqualTo("text/plain; charset=windows-1252");
        assertThat(OutputFormat.PDFA.isPdf()).isTrue();
        assertThat(OutputFormat.JSON.isTextBased()).isTrue();

        TemplateVariable varNullFields = new TemplateVariable("x", VariableKind.TEXT, false, null);
        assertThat(varNullFields.fields()).isEmpty();

        assertThat(new GenerateDocumentRequest("id-1", null, OutputFormat.PDF, null, false, Map.of())
                .isTemplateIdentifierPresent()).isTrue();
        assertThat(new GenerateDocumentRequest(" ", "code-1", OutputFormat.PDF, null, false, Map.of())
                .isTemplateIdentifierPresent()).isTrue();
        assertThat(new GenerateDocumentRequest(" ", null, OutputFormat.PDF, null, false, Map.of())
                .isTemplateIdentifierPresent()).isFalse();
        assertThat(new GenerateDocumentRequest(null, " ", OutputFormat.PDF, null, false, Map.of())
                .isTemplateIdentifierPresent()).isFalse();
    }
}
