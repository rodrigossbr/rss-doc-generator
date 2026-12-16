package br.com.rss.docgenerator.core.domain;

public record PdfConversionOptions(
        boolean pdfA,
        boolean pdfUa
) {

    public static PdfConversionOptions standard() {
        return new PdfConversionOptions(false, false);
    }
}
