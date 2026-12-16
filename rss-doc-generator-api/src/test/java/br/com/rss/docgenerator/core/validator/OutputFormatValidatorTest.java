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
    void shouldAllowNativePdfAndPdfAForOfficeAndHtmlTemplates() {
        for (TemplateType type : new TemplateType[]{
                TemplateType.DOCX,
                TemplateType.ODT,
                TemplateType.XLSX,
                TemplateType.ODS,
                TemplateType.HTML
        }) {
            assertThatCode(() -> validator.validate(
                    new OutputFormatValidationContext(type, type.defaultOutputFormat())))
                    .doesNotThrowAnyException();
            assertThatCode(() -> validator.validate(
                    new OutputFormatValidationContext(type, OutputFormat.PDF)))
                    .doesNotThrowAnyException();
            assertThatCode(() -> validator.validate(
                    new OutputFormatValidationContext(type, OutputFormat.PDFA)))
                    .doesNotThrowAnyException();
        }
    }

    @Test
    void shouldRejectXlsxForDocxTemplate() {
        assertThatThrownBy(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.DOCX, OutputFormat.XLSX)))
                .isInstanceOf(IncompatibleOutputFormatException.class);
    }

    @Test
    void shouldAllowNativeFormatAndRejectPdfForStructuredTextTemplates() {
        for (TemplateType type : new TemplateType[]{
                TemplateType.XML,
                TemplateType.JSON,
                TemplateType.CSV,
                TemplateType.TXT
        }) {
            assertThatCode(() -> validator.validate(
                    new OutputFormatValidationContext(type, type.defaultOutputFormat())))
                    .doesNotThrowAnyException();

            assertThatThrownBy(() -> validator.validate(
                    new OutputFormatValidationContext(type, OutputFormat.PDF)))
                    .isInstanceOf(IncompatibleOutputFormatException.class)
                    .hasMessageContaining(type.name());

            assertThatThrownBy(() -> validator.validate(
                    new OutputFormatValidationContext(type, OutputFormat.PDFA)))
                    .isInstanceOf(IncompatibleOutputFormatException.class)
                    .hasMessageContaining(type.name());
        }

        assertThatThrownBy(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.XML, OutputFormat.HTML)))
                .isInstanceOf(IncompatibleOutputFormatException.class);

        assertThatCode(() -> validator.validate(
                new OutputFormatValidationContext(TemplateType.XML, null)))
                .doesNotThrowAnyException();
    }
}
