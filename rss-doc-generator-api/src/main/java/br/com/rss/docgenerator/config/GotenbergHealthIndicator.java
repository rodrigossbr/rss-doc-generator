package br.com.rss.docgenerator.config;

import br.com.rss.docgenerator.config.properties.GotenbergProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component("gotenberg")
public class GotenbergHealthIndicator implements HealthIndicator {

    private final RestClient gotenbergHealthRestClient;
    private final GotenbergProperties properties;

    public GotenbergHealthIndicator(
            @Qualifier("gotenbergHealthRestClient") RestClient gotenbergHealthRestClient,
            GotenbergProperties properties) {
        this.gotenbergHealthRestClient = gotenbergHealthRestClient;
        this.properties = properties;
    }

    @Override
    public Health health() {
        try {
            ResponseEntity<Void> response = gotenbergHealthRestClient.get()
                    .uri("/health")
                    .retrieve()
                    .toBodilessEntity();

            if (response.getStatusCode().is2xxSuccessful()) {
                return Health.up()
                        .withDetail("url", properties.url())
                        .withDetail("status", response.getStatusCode().value())
                        .build();
            }

            return Health.down()
                    .withDetail("url", properties.url())
                    .withDetail("status", response.getStatusCode().value())
                    .build();
        } catch (RuntimeException ex) {
            return Health.down(ex)
                    .withDetail("url", properties.url())
                    .build();
        }
    }
}
