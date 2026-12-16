package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.core.domain.PdfConversionOptions;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.ports.out.PdfConverterOutputPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GotenbergPdfConverterAdapter implements PdfConverterOutputPort {

    private static final String LIBREOFFICE_CONVERT_URI = "/forms/libreoffice/convert";
    private static final String CHROMIUM_HTML_CONVERT_URI = "/forms/chromium/convert/html";
    private static final String PDFA_STANDARD = "PDF/A-2b";

    private final RestClient restClient;

    public GotenbergPdfConverterAdapter(RestClient gotenbergRestClient) {
        this.restClient = gotenbergRestClient;
    }

    @Override
    public byte[] convertOfficeToPdf(byte[] officeContent, String fileName, PdfConversionOptions options) {
        String effectiveFileName = (fileName != null && !fileName.isBlank())
                ? fileName
                : "document.docx";

        MultiValueMap<String, Object> body = buildMultipartBody(officeContent, effectiveFileName, options);
        return executeConversion(
                LIBREOFFICE_CONVERT_URI,
                body,
                "Falha ao converter o documento (" + effectiveFileName + ") para PDF via Gotenberg.");
    }

    @Override
    public byte[] convertHtmlToPdf(byte[] htmlContent, PdfConversionOptions options) {
        MultiValueMap<String, Object> body = buildMultipartBody(htmlContent, "index.html", options);
        return executeConversion(
                CHROMIUM_HTML_CONVERT_URI,
                body,
                "Falha ao converter o documento HTML para PDF via Gotenberg Chromium.");
    }

    private MultiValueMap<String, Object> buildMultipartBody(
            byte[] content,
            String fileName,
            PdfConversionOptions options) {

        ByteArrayResource fileResource = new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return fileName;
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("files", fileResource);

        if (options != null) {
            if (options.pdfA()) {
                body.add("pdfa", PDFA_STANDARD);
            }
            if (options.pdfUa()) {
                body.add("pdfua", "true");
            }
        }
        return body;
    }

    private byte[] executeConversion(String uri, MultiValueMap<String, Object> body, String errorMessage) {
        try {
            byte[] pdfBytes = restClient.post()
                    .uri(uri)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(byte[].class);

            if (pdfBytes == null || pdfBytes.length == 0) {
                throw new DocumentGenerationException("O serviço Gotenberg retornou um PDF vazio.");
            }
            return pdfBytes;
        } catch (RestClientException ex) {
            throw new DocumentGenerationException(errorMessage, ex);
        }
    }
}
