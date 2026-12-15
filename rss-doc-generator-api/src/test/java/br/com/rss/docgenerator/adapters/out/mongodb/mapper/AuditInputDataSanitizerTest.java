package br.com.rss.docgenerator.adapters.out.mongodb.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AuditInputDataSanitizerTest {

    private final AuditInputDataSanitizer sanitizer = new AuditInputDataSanitizer();

    @Test
    @SuppressWarnings("unchecked")
    void shouldOmitBase64ImagesAndLargeStringsWhileKeepingAuditFields() {
        String hugePayload = "A".repeat(9_000);
        Map<String, Object> input = Map.of(
                "cliente", "Rodrigo",
                "logo", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAUA",
                "assinatura", Map.of("base64", "iVBORw0KGgoAAAANSUhEUg==", "width", 160, "height", 60),
                "anexoGigante", hugePayload,
                "paginas", List.of(
                        Map.of("titulo", "Anexo 1", "foto", "data:image/jpeg;base64,/9j/4AAQSkZJRg==")
                )
        );

        Map<String, Object> sanitized = sanitizer.sanitize(input);

        assertThat(sanitized.get("cliente")).isEqualTo("Rodrigo");
        assertThat((String) sanitized.get("logo")).startsWith("[BASE64_IMAGE_OMITTED");
        assertThat((String) sanitized.get("anexoGigante")).startsWith("[LARGE_CONTENT_OMITTED");

        Map<String, Object> assinatura = (Map<String, Object>) sanitized.get("assinatura");
        assertThat((String) assinatura.get("base64")).startsWith("[BASE64_OMITTED");
        assertThat(assinatura.get("width")).isEqualTo(160);
        assertThat(assinatura.get("height")).isEqualTo(60);

        List<Map<String, Object>> paginas = (List<Map<String, Object>>) sanitized.get("paginas");
        assertThat(paginas.getFirst().get("titulo")).isEqualTo("Anexo 1");
        assertThat((String) paginas.getFirst().get("foto")).startsWith("[BASE64_IMAGE_OMITTED");
    }
}
