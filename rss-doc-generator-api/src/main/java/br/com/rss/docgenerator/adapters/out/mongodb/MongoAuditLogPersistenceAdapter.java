package br.com.rss.docgenerator.adapters.out.mongodb;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.AuditLogEntity;
import br.com.rss.docgenerator.adapters.out.mongodb.mapper.AuditLogEntityMapper;
import br.com.rss.docgenerator.adapters.out.mongodb.repository.AuditLogRepository;
import br.com.rss.docgenerator.core.domain.AuditLogFilter;
import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import br.com.rss.docgenerator.core.ports.out.AuditLogPersistenceOutputPort;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MongoAuditLogPersistenceAdapter implements AuditLogPersistenceOutputPort {

    private final AuditLogRepository repository;
    private final AuditLogEntityMapper mapper;
    private final MongoTemplate mongoTemplate;

    @Override
    public AuditLogRecord save(AuditLogRecord record) {
        AuditLogEntity entity = mapper.toEntity(record);
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(Instant.now());
        }
        AuditLogEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Page<AuditLogRecord> findAll(AuditLogFilter filter, Pageable pageable) {
        Query countQuery = buildFilterQuery(filter);
        long total = mongoTemplate.count(countQuery, AuditLogEntity.class);

        Query pagedQuery = buildFilterQuery(filter).with(pageable);
        List<AuditLogRecord> content = mongoTemplate.find(pagedQuery, AuditLogEntity.class).stream()
                .map(mapper::toDomain)
                .toList();

        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public long deleteExpiredBefore(Instant cutoff, int batchSize) {
        int effectiveBatch = Math.max(1, batchSize);
        long totalDeleted = 0;
        List<AuditLogEntity> batch;

        do {
            batch = repository.findByCreatedAtBefore(cutoff, PageRequest.of(0, effectiveBatch));
            for (AuditLogEntity entity : batch) {
                repository.deleteById(entity.getId());
                totalDeleted++;
            }
        } while (batch.size() == effectiveBatch);

        return totalDeleted;
    }

    private Query buildFilterQuery(AuditLogFilter filter) {
        Query query = new Query();
        if (filter == null) {
            return query;
        }
        if (filter.eventType() != null) {
            query.addCriteria(Criteria.where("eventType").is(filter.eventType()));
        }
        if (filter.status() != null) {
            query.addCriteria(Criteria.where("status").is(filter.status()));
        }
        if (filter.templateCode() != null && !filter.templateCode().isBlank()) {
            query.addCriteria(Criteria.where("templateCode")
                    .regex(Pattern.quote(filter.templateCode()), "i"));
        }
        if (filter.templateId() != null && !filter.templateId().isBlank()) {
            query.addCriteria(Criteria.where("templateId").is(filter.templateId()));
        }
        if (filter.requestId() != null && !filter.requestId().isBlank()) {
            query.addCriteria(Criteria.where("requestId").is(filter.requestId()));
        }
        return query;
    }
}
