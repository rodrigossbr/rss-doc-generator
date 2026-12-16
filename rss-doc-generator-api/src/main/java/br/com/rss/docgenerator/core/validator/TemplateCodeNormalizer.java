package br.com.rss.docgenerator.core.validator;

import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class TemplateCodeNormalizer {

    private static final Pattern COMBINING_DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern INVALID_CHARS = Pattern.compile("[^a-z0-9._-]+");
    private static final Pattern EDGE_PUNCTUATION = Pattern.compile("^[.-]+|[.-]+$");

    private TemplateCodeNormalizer() {
    }

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidTemplateFileException(
                    "Não foi possível determinar um código válido para o template.");
        }

        String decomposed = Normalizer.normalize(raw.trim(), Normalizer.Form.NFD);
        String ascii = COMBINING_DIACRITICS.matcher(decomposed).replaceAll("");
        String slug = INVALID_CHARS.matcher(ascii.toLowerCase(Locale.ROOT)).replaceAll("-");
        String normalized = EDGE_PUNCTUATION.matcher(slug).replaceAll("");

        if (normalized.isBlank()) {
            throw new InvalidTemplateFileException(
                    "O código ou nome informado não contém caracteres alfanuméricos válidos.");
        }
        return normalized;
    }
}
