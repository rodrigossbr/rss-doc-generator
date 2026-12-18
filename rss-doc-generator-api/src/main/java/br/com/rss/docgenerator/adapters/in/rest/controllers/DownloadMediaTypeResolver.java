package br.com.rss.docgenerator.adapters.in.rest.controllers;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import org.springframework.http.MediaType;

final class DownloadMediaTypeResolver {

    private static final String ODT_MEDIA_TYPE = TemplateType.ODT.getMediaType();

    private DownloadMediaTypeResolver() {
    }

    /**
     * ODT possui o MIME type oficial {@code application/vnd.oasis.opendocument.text}, que termina com
     * {@code text}. O {@code swagger-client} (Swagger UI) testa {@code Content-Type} com a regex
     * {@code /(json|xml|yaml|text)\b/} e lê a resposta como texto UTF-8, substituindo bytes do ZIP por
     * {@code U+FFFD} ({@code EF BF BD}) e corrompendo o arquivo. Usar {@code application/octet-stream}
     * no download preserva os bytes íntegros em Swagger UI, navegadores e clientes HTTP.
     */
    static MediaType resolveForAttachment(String mediaType) {
        if (ODT_MEDIA_TYPE.equalsIgnoreCase(mediaType)) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        return MediaType.parseMediaType(mediaType);
    }
}
