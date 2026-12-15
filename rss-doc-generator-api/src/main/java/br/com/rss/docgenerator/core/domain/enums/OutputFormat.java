package br.com.rss.docgenerator.core.domain.enums;

import lombok.Getter;

@Getter
public enum OutputFormat {

    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
    XLSX("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    PDF("pdf", "application/pdf"),
    HTML("html", "text/html; charset=UTF-8"),
    XML("xml", "application/xml; charset=UTF-8"),
    CSV("csv", "text/csv; charset=UTF-8"),
    TXT("txt", "text/plain; charset=UTF-8");

    private final String extension;
    private final String mediaType;

    OutputFormat(String extension, String mediaType) {
        this.extension = extension;
        this.mediaType = mediaType;
    }

}
