package br.com.rss.docgenerator.adapters.out.mongodb.mapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Sanitiza payloads de auditoria antes de gravar no MongoDB (limite BSON de 16 MB),
 * omitindo conteúdos Base64 de imagens ou strings excessivamente grandes.
 */
@Component
public class AuditInputDataSanitizer {

    private static final int MAX_RAW_STRING_LENGTH = 8_192;

    public Map<String, Object> sanitize(Map<String, Object> inputData) {
        if (inputData == null || inputData.isEmpty()) {
            return Map.of();
        }
        return sanitizeMap(inputData);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> sanitizeMap(Map<String, Object> source) {
        Map<String, Object> sanitized = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            sanitized.put(key, sanitizeValue(key, value));
        }
        return sanitized;
    }

    @SuppressWarnings("unchecked")
    private Object sanitizeValue(String key, Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String str) {
            if ("base64".equalsIgnoreCase(key) && !str.isBlank()) {
                return "[BASE64_OMITTED (" + str.length() + " chars)]";
            }
            if (isDataUriImage(str)) {
                return "[BASE64_IMAGE_OMITTED (" + str.length() + " chars)]";
            }
            if (str.length() > MAX_RAW_STRING_LENGTH) {
                return "[LARGE_CONTENT_OMITTED (" + str.length() + " chars)]";
            }
            return str;
        }
        if (value instanceof Map<?, ?> map) {
            return sanitizeMap((Map<String, Object>) map);
        }
        if (value instanceof List<?> list) {
            List<Object> sanitizedList = new ArrayList<>(list.size());
            for (Object item : list) {
                sanitizedList.add(sanitizeValue(key, item));
            }
            return sanitizedList;
        }
        return value;
    }

    private boolean isDataUriImage(String value) {
        String trimmed = value.trim();
        return trimmed.startsWith("data:image/") && trimmed.contains(";base64,");
    }
}
