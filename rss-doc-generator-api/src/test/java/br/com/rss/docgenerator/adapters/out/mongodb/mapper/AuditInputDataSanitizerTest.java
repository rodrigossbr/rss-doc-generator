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

    @Test
    @SuppressWarnings("unchecked")
    void shouldTruncateLargeListsDeepNestingAndSanitizeUnsafeMongoKeys() {
        List<String> largeList = java.util.stream.IntStream.range(0, 150)
                .mapToObj(i -> "item-" + i)
                .toList();

        Map<String, Object> deep = Map.of("leaf", "ok");
        for (int i = 0; i < 12; i++) {
            deep = Map.of("level", deep);
        }

        Map<String, Object> input = Map.of(
                "$operator", "val",
                "empresa.cnpj", "00.000.000/0001-00",
                "itens", largeList,
                "profundo", deep
        );

        Map<String, Object> sanitized = sanitizer.sanitize(input);

        assertThat(sanitized).containsKey("_operator");
        assertThat(sanitized).containsKey("empresa_cnpj");

        List<Object> truncated = (List<Object>) sanitized.get("itens");
        assertThat(truncated).hasSize(101);
        assertThat(truncated.getLast()).isEqualTo("[... +50 item(s) omitido(s)]");

        Object cursor = sanitized.get("profundo");
        for (int i = 0; i < 10; i++) {
            cursor = ((Map<String, Object>) cursor).get("level");
        }
        assertThat(cursor).isEqualTo("[MAX_DEPTH_OMITTED]");
    }

    @Test
    void shouldHandleNullEmptyMapsNullValuesAndBlankKeys() {
        assertThat(sanitizer.sanitize(null)).isEmpty();
        assertThat(sanitizer.sanitize(Map.of())).isEmpty();

        Map<String, Object> edge = new java.util.LinkedHashMap<>();
        edge.put(null, "v1");
        edge.put("   ", null);
        edge.put("base64", "   ");
        edge.put("imgLike", "data:image/png;no-base64");
        edge.put("flag", true);

        Map<String, Object> result = sanitizer.sanitize(edge);
        assertThat(result).containsKey("_");
        assertThat(result.get("base64")).isEqualTo("   ");
        assertThat(result.get("imgLike")).isEqualTo("data:image/png;no-base64");
        assertThat(result.get("flag")).isEqualTo(true);
    }
}
