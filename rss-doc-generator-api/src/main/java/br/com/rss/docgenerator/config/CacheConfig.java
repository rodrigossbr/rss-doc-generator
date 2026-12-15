package br.com.rss.docgenerator.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String TEMPLATES_BY_ID = "templatesById";
    public static final String TEMPLATES_BY_CODE = "templatesByCode";

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager(TEMPLATES_BY_ID, TEMPLATES_BY_CODE);
    }
}
