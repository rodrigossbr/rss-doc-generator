package br.com.rss.docgenerator.adapters.out.mongodb.repository;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.AuditLogEntity;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditLogRepository extends MongoRepository<AuditLogEntity, String> {

    List<AuditLogEntity> findByCreatedAtBefore(Instant cutoff, Pageable pageable);
}
