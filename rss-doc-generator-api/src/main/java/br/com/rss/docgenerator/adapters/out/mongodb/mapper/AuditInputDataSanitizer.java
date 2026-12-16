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
    private static final int MAX_DEPTH = 10;
    private static final int MAX_LIST_ITEMS = 100;

    public Map<String, Object> sanitize(Map<String, Object> inputData) {
        if (inputData == null || inputData.isEmpty()) {
            return Map.of();
        }
        return sanitizeMap(inputData, 0);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> sanitizeMap(Map<String, Object> source, int depth) {
        Map<String, Object> sanitized = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            String safeKey = sanitizeKey(entry.getKey());
            Object value = entry.getValue();
            sanitized.put(safeKey, sanitizeValue(safeKey, value, depth + 1));
        }
        return sanitized;
    }

    @SuppressWarnings("unchecked")
    private Object sanitizeValue(String key, Object value, int depth) {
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
        if (depth > MAX_DEPTH) {
            return "[MAX_DEPTH_OMITTED]";
        }
        if (value instanceof Map<?, ?> map) {
            return sanitizeMap((Map<String, Object>) map, depth);
        }
        if (value instanceof List<?> list) {
            int limit = Math.min(list.size(), MAX_LIST_ITEMS);
            List<Object> sanitizedList = new ArrayList<>(limit + 1);
            for (int i = 0; i < limit; i++) {
                sanitizedList.add(sanitizeValue(key, list.get(i), depth + 1));
            }
            if (list.size() > MAX_LIST_ITEMS) {
                sanitizedList.add("[... +" + (list.size() - MAX_LIST_ITEMS) + " item(s) omitido(s)]");
            }
            return sanitizedList;
        }
        return value;
    }

    private String sanitizeKey(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            return "_";
        }
        String safe = rawKey.replace('.', '_');
        if (safe.startsWith("$")) {
            safe = "_" + safe.substring(1);
        }
        return safe;
    }

    private boolean isDataUriImage(String value) {
        String trimmed = value.trim();
        return trimmed.startsWith("data:image/") && trimmed.contains(";base64,");
    }
}
