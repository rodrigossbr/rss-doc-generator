package br.com.rss.docgenerator.core.domain.enums;

import lombok.Getter;

@Getter
public enum OutputFormat {

    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
    ODT("odt", "application/vnd.oasis.opendocument.text"),
    XLSX("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    ODS("ods", "application/vnd.oasis.opendocument.spreadsheet"),
    PDF("pdf", "application/pdf"),
    PDFA("pdf", "application/pdf"),
    HTML("html", "text/html; charset=UTF-8"),
    XML("xml", "application/xml; charset=UTF-8"),
    JSON("json", "application/json; charset=UTF-8"),
    CSV("csv", "text/csv; charset=UTF-8"),
    TXT("txt", "text/plain; charset=UTF-8");

    private final String extension;
    private final String mediaType;

    OutputFormat(String extension, String mediaType) {
        this.extension = extension;
        this.mediaType = mediaType;
    }

    public boolean isPdf() {
        return this == PDF || this == PDFA;
    }

    public boolean isTextBased() {
        return this == HTML || this == XML || this == JSON || this == CSV || this == TXT;
    }

    public String mediaTypeWithCharset(TextEncoding encoding) {
        if (!isTextBased() || encoding == null) {
            return mediaType;
        }
        String base = mediaType.contains(";") ? mediaType.substring(0, mediaType.indexOf(';')) : mediaType;
        return base + "; charset=" + encoding.getCharsetName();
    }
}
