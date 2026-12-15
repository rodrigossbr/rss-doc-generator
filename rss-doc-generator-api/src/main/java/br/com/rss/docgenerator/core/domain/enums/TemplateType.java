package br.com.rss.docgenerator.core.domain.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Getter
public enum TemplateType {

    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", true),
    XLSX("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", true),
    HTML("html", "text/html", false),
    XML("xml", "application/xml", false),
    CSV("csv", "text/csv", false),
    TXT("txt", "text/plain", false);

    private final String extension;
    private final String mediaType;
    private final boolean officeOpenXml;

    TemplateType(String extension, String mediaType, boolean officeOpenXml) {
        this.extension = extension;
        this.mediaType = mediaType;
        this.officeOpenXml = officeOpenXml;
    }

    public OutputFormat defaultOutputFormat() {
        return switch (this) {
            case DOCX -> OutputFormat.DOCX;
            case XLSX -> OutputFormat.XLSX;
            case HTML -> OutputFormat.HTML;
            case XML -> OutputFormat.XML;
            case CSV -> OutputFormat.CSV;
            case TXT -> OutputFormat.TXT;
        };
    }

    public List<OutputFormat> supportedOutputFormats() {
        return switch (this) {
            case DOCX -> List.of(OutputFormat.DOCX, OutputFormat.PDF);
            default -> List.of(defaultOutputFormat());
        };
    }

    public static Optional<TemplateType> fromExtension(String extension) {
        return Arrays.stream(values())
                .filter(type -> type.extension.equalsIgnoreCase(extension))
                .findFirst();
    }
}
