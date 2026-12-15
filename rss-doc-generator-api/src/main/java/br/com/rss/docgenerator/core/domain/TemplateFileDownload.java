package br.com.rss.docgenerator.core.domain;

import java.io.InputStream;

public record TemplateFileDownload(
        String fileName,
        String contentType,
        long size,
        InputStream contentStream
) {
}
