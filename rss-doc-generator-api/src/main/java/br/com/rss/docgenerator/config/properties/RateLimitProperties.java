package br.com.rss.docgenerator.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.rate-limit")
public record RateLimitProperties(
        @DefaultValue("true")
        boolean enabled,

        @DefaultValue("30")
        @Min(value = 1, message = "A propriedade 'app.rate-limit.max-requests' deve ser maior que zero.")
        int maxRequests,

        @DefaultValue("1m")
        @NotNull(message = "A propriedade 'app.rate-limit.window' é obrigatória.")
        Duration window,

        @DefaultValue("10000")
        @Min(value = 100, message = "A propriedade 'app.rate-limit.max-tracked-clients' deve ser no mínimo 100.")
        int maxTrackedClients,

        @DefaultValue("false")
        boolean trustForwardedHeaders
) {
}
