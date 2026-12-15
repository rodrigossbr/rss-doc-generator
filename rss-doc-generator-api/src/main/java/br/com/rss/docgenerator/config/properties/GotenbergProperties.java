package br.com.rss.docgenerator.config.properties;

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
        Duration readTimeout
) {
}
