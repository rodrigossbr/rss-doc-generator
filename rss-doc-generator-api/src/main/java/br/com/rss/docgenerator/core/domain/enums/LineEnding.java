package br.com.rss.docgenerator.core.domain.enums;

import lombok.Getter;

@Getter
public enum LineEnding {

    LF("\n"),
    CRLF("\r\n");

    private final String separator;

    LineEnding(String separator) {
        this.separator = separator;
    }

    public String normalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String unified = text.replace("\r\n", "\n").replace("\r", "\n");
        return this == CRLF ? unified.replace("\n", "\r\n") : unified;
    }
}
