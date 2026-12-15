package br.com.rss.docgenerator.adapters.out.engine;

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

    private final RestClient restClient;

    public GotenbergPdfConverterAdapter(RestClient gotenbergRestClient) {
        this.restClient = gotenbergRestClient;
    }

    @Override
    public byte[] convertDocxToPdf(byte[] docxContent, String fileName) {
        String effectiveFileName = (fileName != null && fileName.toLowerCase().endsWith(".docx"))
                ? fileName
                : "document.docx";

        ByteArrayResource fileResource = new ByteArrayResource(docxContent) {
            @Override
            public String getFilename() {
                return effectiveFileName;
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("files", fileResource);

        try {
            byte[] pdfBytes = restClient.post()
                    .uri(LIBREOFFICE_CONVERT_URI)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(byte[].class);

            if (pdfBytes == null || pdfBytes.length == 0) {
                throw new DocumentGenerationException("O serviço Gotenberg retornou um PDF vazio.");
            }
            return pdfBytes;
        } catch (RestClientException ex) {
            throw new DocumentGenerationException(
                    "Falha ao converter o documento DOCX para PDF via Gotenberg.", ex);
        }
    }
}
