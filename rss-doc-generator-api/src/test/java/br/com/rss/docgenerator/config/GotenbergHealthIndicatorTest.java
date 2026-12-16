package br.com.rss.docgenerator.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.config.properties.GotenbergProperties;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class GotenbergHealthIndicatorTest {

    private final GotenbergProperties properties = new GotenbergProperties(
            "http://localhost:3000",
            Duration.ofSeconds(5),
            Duration.ofSeconds(60),
            Duration.ofSeconds(3),
            2,
            Duration.ofMillis(500));

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void shouldReportUpWhenGotenbergHealthReturns2xx() {
        RestClient restClient = mock(RestClient.class);
        RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        when(restClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri("/health")).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(ResponseEntity.ok().build());

        GotenbergHealthIndicator indicator = new GotenbergHealthIndicator(restClient, properties);
        Health health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("url", "http://localhost:3000");
    }

    @Test
    void shouldReportDownWhenGotenbergIsUnreachable() {
        RestClient restClient = mock(RestClient.class);
        when(restClient.get()).thenThrow(new RestClientException("Connection refused"));

        GotenbergHealthIndicator indicator = new GotenbergHealthIndicator(restClient, properties);
        Health health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails()).containsEntry("url", "http://localhost:3000");
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void shouldReportDownWhenGotenbergHealthReturnsNon2xx() {
        RestClient restClient = mock(RestClient.class);
        RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        when(restClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri("/health")).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(ResponseEntity.status(503).build());

        GotenbergHealthIndicator indicator = new GotenbergHealthIndicator(restClient, properties);
        Health health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails()).containsEntry("status", 503);
    }
}
