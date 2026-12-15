package br.com.rss.docgenerator.config.properties;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(
        @DefaultValue({"http://localhost:4200", "http://localhost:3000"})
        @NotEmpty(message = "A propriedade 'app.cors.allowed-origins' deve informar ao menos uma origem.")
        List<String> allowedOrigins
) {
}
