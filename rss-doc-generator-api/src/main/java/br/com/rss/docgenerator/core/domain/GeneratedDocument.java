package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

public record GeneratedDocument(
        String storedDocumentId,
        String fileName,
        String contentType,
        OutputFormat format,
        long size,
        InputStream contentStream
) {

    public static GeneratedDocument fromBytes(
            String storedDocumentId,
            String fileName,
            String contentType,
            OutputFormat format,
            byte[] content) {
        return new GeneratedDocument(
                storedDocumentId,
                fileName,
                contentType,
                format,
                content.length,
                new ByteArrayInputStream(content)
        );
    }
}
