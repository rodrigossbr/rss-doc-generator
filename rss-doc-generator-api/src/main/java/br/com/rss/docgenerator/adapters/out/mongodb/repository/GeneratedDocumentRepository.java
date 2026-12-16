package br.com.rss.docgenerator.adapters.out.mongodb.repository;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.GeneratedDocumentEntity;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface GeneratedDocumentRepository extends MongoRepository<GeneratedDocumentEntity, String> {

    Page<GeneratedDocumentEntity> findByTemplateId(String templateId, Pageable pageable);

    Page<GeneratedDocumentEntity> findByCode(String code, Pageable pageable);

    List<GeneratedDocumentEntity> findByCreatedAtBefore(Instant cutoff, Pageable pageable);
}
