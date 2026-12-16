package br.com.rss.docgenerator.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.cache")
public record CacheProperties(
        @DefaultValue("500")
        @Min(value = 10, message = "A propriedade 'app.cache.max-size' deve ser no mínimo 10.")
        int maxSize,

        @DefaultValue("10m")
        @NotNull(message = "A propriedade 'app.cache.ttl' é obrigatória.")
        Duration ttl
) {
}
