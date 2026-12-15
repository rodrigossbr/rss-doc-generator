package br.com.rss.docgenerator.adapters.out.mongodb.repository;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.DocumentTemplateEntity;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DocumentTemplateRepository extends MongoRepository<DocumentTemplateEntity, String> {

    Optional<DocumentTemplateEntity> findByCode(String code);

    boolean existsByCode(String code);
}
