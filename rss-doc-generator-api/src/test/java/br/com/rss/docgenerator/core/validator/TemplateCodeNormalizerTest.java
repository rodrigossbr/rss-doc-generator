package br.com.rss.docgenerator.core.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import org.junit.jupiter.api.Test;

class TemplateCodeNormalizerTest {

    @Test
    void shouldStripDiacriticsAndPreserveDotsAndUnderscores() {
        assertThat(TemplateCodeNormalizer.normalize("Certidão de Débitos — Órgão Público"))
                .isEqualTo("certidao-de-debitos-orgao-publico");
        assertThat(TemplateCodeNormalizer.normalize("Contrato.v2_Oficial"))
                .isEqualTo("contrato.v2_oficial");
        assertThat(TemplateCodeNormalizer.normalize("...---relatorio.2026---..."))
                .isEqualTo("relatorio.2026");
    }

    @Test
    void shouldRejectBlankOrSymbolOnlyCode() {
        assertThatThrownBy(() -> TemplateCodeNormalizer.normalize(null))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> TemplateCodeNormalizer.normalize("   "))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> TemplateCodeNormalizer.normalize("!!!@@@###"))
                .isInstanceOf(InvalidTemplateFileException.class)
                .hasMessageContaining("alfanuméricos");
    }
}
