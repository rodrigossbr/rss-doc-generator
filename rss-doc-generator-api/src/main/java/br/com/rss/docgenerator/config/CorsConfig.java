package br.com.rss.docgenerator.config;

import br.com.rss.docgenerator.adapters.in.rest.controllers.DocumentController;
import br.com.rss.docgenerator.config.properties.CorsProperties;
import br.com.rss.docgenerator.config.web.GenerateRateLimitFilter;
import br.com.rss.docgenerator.config.web.RequestCorrelationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class CorsConfig implements WebMvcConfigurer {

    private final CorsProperties corsProperties;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(corsProperties.allowedOrigins().toArray(String[]::new))
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders(
                        HttpHeaders.CONTENT_DISPOSITION,
                        DocumentController.GENERATED_DOCUMENT_ID_HEADER,
                        RequestCorrelationFilter.REQUEST_ID_HEADER,
                        GenerateRateLimitFilter.RATE_LIMIT_HEADER,
                        GenerateRateLimitFilter.RATE_LIMIT_REMAINING_HEADER
                )
                .maxAge(3600);
    }
}
