package br.com.rss.docgenerator.core.domain.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.Getter;

@Getter
public enum TemplateType {

    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", true),
    ODT("odt", "application/vnd.oasis.opendocument.text", true),
    XLSX("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", true),
    ODS("ods", "application/vnd.oasis.opendocument.spreadsheet", true),
    HTML("html", "text/html", false),
    XML("xml", "application/xml", false),
    CSV("csv", "text/csv", false),
    TXT("txt", "text/plain", false);

    private final String extension;
    private final String mediaType;
    private final boolean zipArchive;

    TemplateType(String extension, String mediaType, boolean zipArchive) {
        this.extension = extension;
        this.mediaType = mediaType;
        this.zipArchive = zipArchive;
    }

    public OutputFormat defaultOutputFormat() {
        return switch (this) {
            case DOCX -> OutputFormat.DOCX;
            case ODT -> OutputFormat.ODT;
            case XLSX -> OutputFormat.XLSX;
            case ODS -> OutputFormat.ODS;
            case HTML -> OutputFormat.HTML;
            case XML -> OutputFormat.XML;
            case CSV -> OutputFormat.CSV;
            case TXT -> OutputFormat.TXT;
        };
    }

    public List<OutputFormat> supportedOutputFormats() {
        return switch (this) {
            case DOCX -> List.of(OutputFormat.DOCX, OutputFormat.PDF, OutputFormat.PDFA);
            case ODT -> List.of(OutputFormat.ODT, OutputFormat.PDF, OutputFormat.PDFA);
            case XLSX -> List.of(OutputFormat.XLSX, OutputFormat.PDF, OutputFormat.PDFA);
            case ODS -> List.of(OutputFormat.ODS, OutputFormat.PDF, OutputFormat.PDFA);
            case HTML -> List.of(OutputFormat.HTML, OutputFormat.PDF, OutputFormat.PDFA);
            default -> List.of(defaultOutputFormat());
        };
    }

    public boolean supportsImages() {
        return this == DOCX || this == ODT || this == XLSX || this == ODS || this == HTML;
    }

    public boolean supportsPageBreak() {
        return this == DOCX || this == ODT || this == HTML;
    }

    public static Optional<TemplateType> fromExtension(String extension) {
        return Arrays.stream(values())
                .filter(type -> type.extension.equalsIgnoreCase(extension))
                .findFirst();
    }
}
