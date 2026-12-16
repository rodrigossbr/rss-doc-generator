package br.com.rss.docgenerator.core.validator;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.exception.BusinessException;
import br.com.rss.docgenerator.core.ports.in.GenerateDocumentInputPort.GenerateDocumentCommand;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GenerateDocumentCommandValidatorTest {

    private final GenerateDocumentCommandValidator validator = new GenerateDocumentCommandValidator();

    @Test
    void shouldAcceptCommandWithTemplateIdOrCode() {
        assertThatCode(() -> validator.validate(new GenerateDocumentCommand(
                "tpl-1", null, OutputFormat.PDF, "doc", Map.of(), false)))
                .doesNotThrowAnyException();

        assertThatCode(() -> validator.validate(new GenerateDocumentCommand(
                null, "contrato", OutputFormat.PDF, "doc", Map.of(), false)))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectCommandWithoutTemplateIdAndCode() {
        assertThatThrownBy(() -> validator.validate(new GenerateDocumentCommand(
                " ", null, OutputFormat.PDF, "doc", Map.of(), false)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("templateId")
                .hasMessageContaining("code");

        assertThatThrownBy(() -> validator.validate(new GenerateDocumentCommand(
                null, " ", OutputFormat.PDF, "doc", Map.of(), false)))
                .isInstanceOf(BusinessException.class);
    }
}
