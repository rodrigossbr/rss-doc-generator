package br.com.rss.docgenerator.core.validator;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.validator.TemplateFileValidator.TemplateFileValidationContext;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class TemplateFileValidatorTest {

    private static final byte[] VALID_ZIP_BYTES = new byte[]{0x50, 0x4B, 0x03, 0x04, 0x14, 0x00};

    private final Validator<TemplateFileValidationContext> validator = new TemplateFileValidator();

    @Test
    void shouldAcceptOfficeOpenDocumentAndTextTemplates() {
        assertThatCode(() -> validator.validate(
                new TemplateFileValidationContext("modelo.DOCX", VALID_ZIP_BYTES)))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new TemplateFileValidationContext("oficio.odt", VALID_ZIP_BYTES)))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new TemplateFileValidationContext("planilha.xlsx", VALID_ZIP_BYTES)))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new TemplateFileValidationContext("balanco.ods", VALID_ZIP_BYTES)))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new TemplateFileValidationContext("email.html", "<h1>${nome}</h1>".getBytes(StandardCharsets.UTF_8))))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new TemplateFileValidationContext("nota.xml", "<nfe>${id}</nfe>".getBytes(StandardCharsets.UTF_8))))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new TemplateFileValidationContext("export.csv", "a;b\n${a};${b}".getBytes(StandardCharsets.UTF_8))))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(
                new TemplateFileValidationContext("aviso.txt", "Olá ${nome}".getBytes(StandardCharsets.UTF_8))))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectEmptyOrInvalidZipContent() {
        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("modelo.docx", new byte[0])))
                .isInstanceOf(InvalidTemplateFileException.class);

        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("modelo.docx", "not-a-zip".getBytes(StandardCharsets.UTF_8))))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("DOCX (.docx)");

        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("oficio.odt", "not-a-zip".getBytes(StandardCharsets.UTF_8))))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("ODT (.odt)");
    }

    @Test
    void shouldRejectBinaryContentDisguisedAsTextTemplate() {
        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("email.html", new byte[]{0x50, 0x4B, 0x00, 0x04})))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("binários");
    }

    @Test
    void shouldRejectUnsupportedExtension() {
        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("modelo.pdf", VALID_ZIP_BYTES)))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("modelo.json", "{}".getBytes(StandardCharsets.UTF_8))))
                .isInstanceOf(InvalidTemplateFileException.class);
    }

    @Test
    void shouldRejectNullContentMissingExtensionShortZipAndInvalidUtf8Text() {
        assertThatThrownBy(() -> validator.validate(new TemplateFileValidationContext("a.txt", null)))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> validator.validate(new TemplateFileValidationContext(null, VALID_ZIP_BYTES)))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> validator.validate(new TemplateFileValidationContext("semextensao", VALID_ZIP_BYTES)))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("curto.docx", new byte[]{0x50, 0x4B})))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("bad.docx", new byte[]{0x50, 0x4B, 0x03, 0x09})))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("bad.docx", new byte[]{0x50, 0x4B, 0x09, 0x04})))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("bad.docx", new byte[]{0x50, 0x09, 0x03, 0x04})))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> validator.validate(
                new TemplateFileValidationContext("bad.txt", new byte[]{(byte) 0xFF, (byte) 0xFE})))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("UTF-8");
    }
}
