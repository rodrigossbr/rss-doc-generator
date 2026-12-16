package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.config.properties.GotenbergProperties;
import br.com.rss.docgenerator.core.domain.PdfConversionOptions;
import br.com.rss.docgenerator.core.exception.ExternalServiceException;
import br.com.rss.docgenerator.core.ports.out.PdfConverterOutputPort;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
public class GotenbergPdfConverterAdapter implements PdfConverterOutputPort {

    private static final String LIBREOFFICE_CONVERT_URI = "/forms/libreoffice/convert";
    private static final String CHROMIUM_HTML_CONVERT_URI = "/forms/chromium/convert/html";
    private static final String PDFA_STANDARD = "PDF/A-2b";

    private final RestClient restClient;
    private final int maxRetries;
    private final Duration retryDelay;

    @Autowired
    public GotenbergPdfConverterAdapter(
            @Qualifier("gotenbergRestClient") RestClient gotenbergRestClient,
            GotenbergProperties properties) {
        this(gotenbergRestClient, properties.maxRetries(), properties.retryDelay());
    }

    GotenbergPdfConverterAdapter(RestClient gotenbergRestClient, int maxRetries, Duration retryDelay) {
        this.restClient = gotenbergRestClient;
        this.maxRetries = Math.max(0, maxRetries);
        this.retryDelay = retryDelay != null ? retryDelay : Duration.ZERO;
    }

    @Override
    public byte[] convertOfficeToPdf(byte[] officeContent, String fileName, PdfConversionOptions options) {
        String effectiveFileName = (fileName != null && !fileName.isBlank())
                ? fileName
                : "document.docx";

        MultiValueMap<String, Object> body = buildMultipartBody(officeContent, effectiveFileName, options);
        return executeConversionWithRetry(
                LIBREOFFICE_CONVERT_URI,
                body,
                "Falha ao converter o documento (" + effectiveFileName + ") para PDF via Gotenberg.");
    }

    @Override
    public byte[] convertHtmlToPdf(byte[] htmlContent, PdfConversionOptions options) {
        MultiValueMap<String, Object> body = buildMultipartBody(htmlContent, "index.html", options);
        return executeConversionWithRetry(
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

    private byte[] executeConversionWithRetry(
            String uri,
            MultiValueMap<String, Object> body,
            String errorMessage) {

        int totalAttempts = maxRetries + 1;
        RestClientException lastException = null;

        for (int attempt = 1; attempt <= totalAttempts; attempt++) {
            try {
                byte[] pdfBytes = restClient.post()
                        .uri(uri)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(body)
                        .retrieve()
                        .body(byte[].class);

                if (pdfBytes == null || pdfBytes.length == 0) {
                    throw new ExternalServiceException("O serviço Gotenberg retornou um PDF vazio.");
                }
                return pdfBytes;
            } catch (HttpClientErrorException ex) {
                throw new ExternalServiceException(errorMessage, ex);
            } catch (RestClientException ex) {
                lastException = ex;
                if (attempt < totalAttempts) {
                    log.warn("Falha transitória ao chamar Gotenberg ({}) na tentativa {}/{}: {}",
                            uri, attempt, totalAttempts, ex.getMessage());
                    sleepBeforeRetry(attempt);
                }
            }
        }

        throw new ExternalServiceException(errorMessage, lastException);
    }

    private void sleepBeforeRetry(int attempt) {
        long delayMs = retryDelay.toMillis() * attempt;
        if (delayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
