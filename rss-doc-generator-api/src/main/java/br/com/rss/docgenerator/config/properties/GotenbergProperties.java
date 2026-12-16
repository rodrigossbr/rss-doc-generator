package br.com.rss.docgenerator.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "gotenberg")
public record GotenbergProperties(
        @DefaultValue("http://localhost:3000")
        @NotBlank(message = "A propriedade 'gotenberg.url' é obrigatória.")
        String url,

        @DefaultValue("5s")
        @NotNull(message = "A propriedade 'gotenberg.connect-timeout' é obrigatória.")
        Duration connectTimeout,

        @DefaultValue("60s")
        @NotNull(message = "A propriedade 'gotenberg.read-timeout' é obrigatória.")
        Duration readTimeout,

        @DefaultValue("3s")
        @NotNull(message = "A propriedade 'gotenberg.health-timeout' é obrigatória.")
        Duration healthTimeout,

        @DefaultValue("2")
        @Min(value = 0, message = "A propriedade 'gotenberg.max-retries' não pode ser negativa.")
        int maxRetries,

        @DefaultValue("500ms")
        @NotNull(message = "A propriedade 'gotenberg.retry-delay' é obrigatória.")
        Duration retryDelay
) {
}
