package br.com.rss.docgenerator.core.ports.out;

public interface PdfConverterOutputPort {

    byte[] convertDocxToPdf(byte[] docxContent, String fileName);
}
