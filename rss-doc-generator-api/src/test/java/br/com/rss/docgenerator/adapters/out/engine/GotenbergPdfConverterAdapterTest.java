package br.com.rss.docgenerator.adapters.out.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import br.com.rss.docgenerator.config.properties.GotenbergProperties;
import br.com.rss.docgenerator.core.domain.PdfConversionOptions;
import br.com.rss.docgenerator.core.exception.ExternalServiceException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class GotenbergPdfConverterAdapterTest {

    private MockRestServiceServer server;
    private GotenbergPdfConverterAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://gotenberg.local:3000");
        server = MockRestServiceServer.bindTo(builder).build();
        adapter = new GotenbergPdfConverterAdapter(builder.build(), 2, Duration.ZERO);
    }

    @Test
    void shouldConvertOfficeToPdfAWithPdfUaViaLibreOfficeRoute() {
        byte[] expectedPdf = "%PDF-1.7".getBytes(StandardCharsets.UTF_8);

        server.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(Matchers.containsString("name=\"files\"; filename=\"oficio.odt\"")))
                .andExpect(content().string(Matchers.containsString("PDF/A-2b")))
                .andExpect(content().string(Matchers.containsString("name=\"pdfua\"")))
                .andRespond(withSuccess(expectedPdf, MediaType.APPLICATION_PDF));

        byte[] result = adapter.convertOfficeToPdf(
                "odt-bytes".getBytes(StandardCharsets.UTF_8),
                "oficio.odt",
                new PdfConversionOptions(true, true));

        assertThat(result).isEqualTo(expectedPdf);
        server.verify();
    }

    @Test
    void shouldConvertHtmlToPdfViaChromiumRouteUsingIndexHtmlFilename() {
        byte[] expectedPdf = "%PDF-1.7-HTML".getBytes(StandardCharsets.UTF_8);

        server.expect(requestTo("http://gotenberg.local:3000/forms/chromium/convert/html"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(Matchers.containsString("filename=\"index.html\"")))
                .andExpect(content().string(Matchers.containsString("PDF/A-2b")))
                .andRespond(withSuccess(expectedPdf, MediaType.APPLICATION_PDF));

        byte[] result = adapter.convertHtmlToPdf(
                "<h1>Certidão</h1>".getBytes(StandardCharsets.UTF_8),
                new PdfConversionOptions(true, false));

        assertThat(result).isEqualTo(expectedPdf);
        server.verify();
    }

    @Test
    void shouldRetryTransientServerErrorAndSucceedOnSecondAttempt() {
        byte[] expectedPdf = "%PDF-RECOVERED".getBytes(StandardCharsets.UTF_8);

        server.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());
        server.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(expectedPdf, MediaType.APPLICATION_PDF));

        byte[] result = adapter.convertOfficeToPdf(
                "docx".getBytes(StandardCharsets.UTF_8),
                "doc.docx",
                PdfConversionOptions.standard());

        assertThat(result).isEqualTo(expectedPdf);
        server.verify();
    }

    @Test
    void shouldThrowExternalServiceExceptionAfterExhaustingRetries() {
        server.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andRespond(withServerError());
        server.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andRespond(withServerError());
        server.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> adapter.convertOfficeToPdf(
                "docx".getBytes(StandardCharsets.UTF_8),
                "doc.docx",
                PdfConversionOptions.standard()))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessageContaining("Gotenberg");

        server.verify();
    }

    @Test
    void shouldNotRetryOn4xxClientError() {
        server.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andRespond(withBadRequest());

        assertThatThrownBy(() -> adapter.convertOfficeToPdf(
                "docx".getBytes(StandardCharsets.UTF_8),
                "doc.docx",
                PdfConversionOptions.standard()))
                .isInstanceOf(ExternalServiceException.class);

        server.verify();
    }

    @Test
    void shouldHandleDefaultFileNameNullOptionsEmptyPdfAndRetryDelay() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://gotenberg.local:3000");
        MockRestServiceServer localServer = MockRestServiceServer.bindTo(builder).build();
        GotenbergProperties props = new GotenbergProperties(
                "http://gotenberg.local:3000",
                Duration.ofSeconds(1),
                Duration.ofSeconds(5),
                Duration.ofSeconds(1),
                1,
                Duration.ofMillis(1));
        GotenbergPdfConverterAdapter delayedAdapter = new GotenbergPdfConverterAdapter(builder.build(), props);

        localServer.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andExpect(content().string(Matchers.containsString("filename=\"document.docx\"")))
                .andRespond(withServerError());
        localServer.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andRespond(withSuccess(new byte[0], MediaType.APPLICATION_PDF));

        assertThatThrownBy(() -> delayedAdapter.convertOfficeToPdf(
                "docx".getBytes(StandardCharsets.UTF_8),
                "   ",
                null))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessageContaining("PDF vazio");

        localServer.verify();
        localServer.reset();
        localServer.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andRespond(withSuccess("%PDF".getBytes(StandardCharsets.UTF_8), MediaType.APPLICATION_PDF));
        assertThat(delayedAdapter.convertOfficeToPdf("docx".getBytes(StandardCharsets.UTF_8), null, null))
                .isEqualTo("%PDF".getBytes(StandardCharsets.UTF_8));

        localServer.verify();

        // Testa InterruptedException durante sleepBeforeRetry
        localServer.reset();
        localServer.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andRespond(withServerError());
        localServer.expect(requestTo("http://gotenberg.local:3000/forms/libreoffice/convert"))
                .andRespond(withSuccess("%PDF".getBytes(StandardCharsets.UTF_8), MediaType.APPLICATION_PDF));

        Thread.currentThread().interrupt();
        try {
            assertThat(delayedAdapter.convertOfficeToPdf("docx".getBytes(StandardCharsets.UTF_8), "a.docx", null))
                    .isEqualTo("%PDF".getBytes(StandardCharsets.UTF_8));
            assertThat(Thread.interrupted()).isTrue();
        } finally {
            Thread.interrupted();
        }
        localServer.verify();
    }
}
