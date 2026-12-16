package br.com.rss.docgenerator.core.ports.out;

import br.com.rss.docgenerator.core.domain.PdfConversionOptions;

public interface PdfConverterOutputPort {

    byte[] convertOfficeToPdf(byte[] officeContent, String fileName, PdfConversionOptions options);

    byte[] convertHtmlToPdf(byte[] htmlContent, PdfConversionOptions options);
}
