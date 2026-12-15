package br.com.rss.docgenerator.core.validator;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.IncompatibleOutputFormatException;
import br.com.rss.docgenerator.core.validator.OutputFormatValidator.OutputFormatValidationContext;
import org.junit.jupiter.api.Test;

class OutputFormatValidatorTest {

    private final Validator<OutputFormatValidationContext> validator = new OutputFormatValidator();

    @Test
    void shouldAllowDocxAndPdfForDocxTemplate() {
        assertThatCode(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.DOCX, OutputFormat.DOCX)))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.DOCX, OutputFormat.PDF)))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectXlsxForDocxTemplate() {
        assertThatThrownBy(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.DOCX, OutputFormat.XLSX)))
                .isInstanceOf(IncompatibleOutputFormatException.class);
    }

    @Test
    void shouldAllowNativeFormatAndRejectPdfForNonDocxTemplates() {
        assertThatCode(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.XLSX, OutputFormat.XLSX)))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.HTML, OutputFormat.HTML)))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.XML, OutputFormat.XML)))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.CSV, OutputFormat.CSV)))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.TXT, OutputFormat.TXT)))
                .doesNotThrowAnyException();

        assertThatThrownBy(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.XLSX, OutputFormat.PDF)))
                .isInstanceOf(IncompatibleOutputFormatException.class)
                .hasMessageContaining("Word (.docx)");

        assertThatThrownBy(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.HTML, OutputFormat.PDF)))
                .isInstanceOf(IncompatibleOutputFormatException.class)
                .hasMessageContaining("Word (.docx)");

        assertThatThrownBy(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.XML, OutputFormat.HTML)))
                .isInstanceOf(IncompatibleOutputFormatException.class);
    }
}
