package br.com.rss.docgenerator.config;

import br.com.rss.docgenerator.config.properties.GotenbergProperties;
import br.com.rss.docgenerator.config.properties.RetentionProperties;
import br.com.rss.docgenerator.core.ports.in.GetRetentionPolicyInputPort;
import br.com.rss.docgenerator.core.usecase.GetRetentionPolicyUseCase;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class BeanConfiguration {

    @Bean
    public GetRetentionPolicyInputPort getRetentionPolicyInputPort(RetentionProperties properties) {
        return new GetRetentionPolicyUseCase(
                properties.generatedDocumentsDays(),
                properties.auditLogsDays(),
                properties.cleanupCron(),
                properties.batchSize());
    }

    @Bean
    public RestClient gotenbergRestClient(GotenbergProperties properties) {
        return buildRestClient(properties.url(), properties.connectTimeout(), properties.readTimeout());
    }

    @Bean
    public RestClient gotenbergHealthRestClient(GotenbergProperties properties) {
        return buildRestClient(properties.url(), properties.healthTimeout(), properties.healthTimeout());
    }

    private RestClient buildRestClient(String baseUrl, Duration connectTimeout, Duration readTimeout) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(readTimeout);

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
