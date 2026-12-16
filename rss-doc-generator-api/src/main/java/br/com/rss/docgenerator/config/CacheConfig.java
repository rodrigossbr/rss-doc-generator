package br.com.rss.docgenerator.config;

import br.com.rss.docgenerator.config.cache.BoundedTtlCache;
import br.com.rss.docgenerator.config.properties.CacheProperties;
import java.util.List;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String TEMPLATES_BY_ID = "templatesById";
    public static final String TEMPLATES_BY_CODE = "templatesByCode";

    @Bean
    public CacheManager cacheManager(CacheProperties properties) {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(List.of(
                new BoundedTtlCache(TEMPLATES_BY_ID, properties.maxSize(), properties.ttl()),
                new BoundedTtlCache(TEMPLATES_BY_CODE, properties.maxSize(), properties.ttl())
        ));
        return cacheManager;
    }
}
