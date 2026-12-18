package br.com.rss.docgenerator.adapters.out.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.DocumentTemplateEntity;
import br.com.rss.docgenerator.adapters.out.mongodb.mapper.DocumentTemplateEntityMapper;
import br.com.rss.docgenerator.adapters.out.mongodb.repository.DocumentTemplateRepository;
import br.com.rss.docgenerator.config.CacheConfig;
import br.com.rss.docgenerator.config.properties.CacheProperties;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import java.io.InputStream;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

class TemplateCacheProxyTest {

    @Test
    void shouldCacheFoundTemplatesSkipEmptyOptionalsAndEvictOnMutationsViaSpringProxy() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(TestCacheConfig.class)) {
            TemplatePersistenceOutputPort port = ctx.getBean(TemplatePersistenceOutputPort.class);
            DocumentTemplateRepository repository = ctx.getBean(DocumentTemplateRepository.class);
            GridFsTemplate gridFsTemplate = ctx.getBean(GridFsTemplate.class);

            DocumentTemplateEntity entity = DocumentTemplateEntity.builder()
                    .id("6b24518ff63810eeec7e6ef8")
                    .code("contrato")
                    .name("Contrato")
                    .type(TemplateType.DOCX)
                    .originalFileName("contrato.docx")
                    .contentType(TemplateType.DOCX.getMediaType())
                    .size(100)
                    .storageFileId(new ObjectId().toHexString())
                    .variables(List.of())
                    .build();

            when(repository.findById("6b24518ff63810eeec7e6ef8")).thenReturn(Optional.of(entity));
            when(repository.findById("missing")).thenReturn(Optional.empty());
            when(repository.findByCode("contrato")).thenReturn(Optional.of(entity));
            when(repository.save(any())).thenReturn(entity);
            when(gridFsTemplate.store(any(InputStream.class), any(String.class), any(String.class)))
                    .thenReturn(new ObjectId());

            // 1. findById encontrado (1ª chamada consulta repo, 2ª vem do cache)
            assertThat(port.findById("6b24518ff63810eeec7e6ef8")).isPresent();
            assertThat(port.findById("6b24518ff63810eeec7e6ef8")).isPresent();
            verify(repository, times(1)).findById("6b24518ff63810eeec7e6ef8");

            // 2. findById vazio não é cacheado
            assertThat(port.findById("missing")).isEmpty();
            assertThat(port.findById("missing")).isEmpty();
            verify(repository, times(2)).findById("missing");

            // 3. findByCode encontrado (1ª chamada consulta repo, 2ª vem do cache)
            assertThat(port.findByCode("contrato")).isPresent();
            assertThat(port.findByCode("contrato")).isPresent();
            verify(repository, times(1)).findByCode("contrato");

            // 4. save / update / deleteById executam @CacheEvict sem erro SpEL
            DocumentTemplate domain = new DocumentTemplateEntityMapper().toDomain(entity);
            port.save(domain, new byte[] {1, 2, 3});
            port.update(domain, null);
            port.deleteById(entity.getId(), entity.getStorageFileId());

            // Após evict, findById volta a consultar o repositório
            assertThat(port.findById("6b24518ff63810eeec7e6ef8")).isPresent();
            verify(repository, times(2)).findById("6b24518ff63810eeec7e6ef8");
        }
    }

    @Configuration
    @Import(CacheConfig.class)
    static class TestCacheConfig {

        @Bean
        CacheProperties cacheProperties() {
            return new CacheProperties(100, Duration.ofMinutes(5));
        }

        @Bean
        DocumentTemplateRepository repository() {
            return mock(DocumentTemplateRepository.class);
        }

        @Bean
        MongoTemplate mongoTemplate() {
            return mock(MongoTemplate.class);
        }

        @Bean
        GridFsTemplate gridFsTemplate() {
            return mock(GridFsTemplate.class);
        }

        @Bean
        DocumentTemplateEntityMapper mapper() {
            return new DocumentTemplateEntityMapper();
        }

        @Bean
        TemplatePersistenceOutputPort adapter(
                DocumentTemplateRepository repository,
                DocumentTemplateEntityMapper mapper,
                MongoTemplate mongoTemplate,
                GridFsTemplate gridFsTemplate) {
            return new MongoTemplatePersistenceAdapter(repository, mapper, mongoTemplate, gridFsTemplate);
        }
    }
}
