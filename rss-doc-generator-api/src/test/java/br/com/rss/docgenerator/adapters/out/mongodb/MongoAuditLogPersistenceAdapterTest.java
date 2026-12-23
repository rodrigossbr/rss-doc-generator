package br.com.rss.docgenerator.adapters.out.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.AuditLogEntity;
import br.com.rss.docgenerator.adapters.out.mongodb.mapper.AuditLogEntityMapper;
import br.com.rss.docgenerator.adapters.out.mongodb.repository.AuditLogRepository;
import br.com.rss.docgenerator.core.domain.AuditLogFilter;
import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

@ExtendWith(MockitoExtension.class)
class MongoAuditLogPersistenceAdapterTest {

    @Mock
    private AuditLogRepository repository;

    @Mock
    private MongoTemplate mongoTemplate;

    private MongoAuditLogPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new MongoAuditLogPersistenceAdapter(repository, new AuditLogEntityMapper(), mongoTemplate);
    }

    @Test
    void shouldSaveFindWithFiltersAndDeleteExpiredAuditLogs() {
        AuditLogRecord toSave = AuditLogRecord.builder()
                .eventType(AuditEventType.DOCUMENT_GENERATED)
                .status(AuditLogStatus.SUCCESS)
                .requestId("req-1")
                .templateId("tpl-1")
                .templateCode("contrato")
                .templateName("Contrato")
                .templateType(TemplateType.DOCX)
                .outputFormat(OutputFormat.PDF)
                .fileName("contrato.pdf")
                .sizeBytes(1024L)
                .durationMs(45L)
                .storedCopy(false)
                .build();

        when(repository.save(any(AuditLogEntity.class))).thenAnswer(inv -> {
            AuditLogEntity entity = inv.getArgument(0);
            entity.setId("log-1");
            return entity;
        });

        AuditLogRecord saved = adapter.save(toSave);
        assertThat(saved.getId()).isEqualTo("log-1");
        assertThat(saved.getCreatedAt()).isNotNull();

        AuditLogEntity existingEntity = AuditLogEntity.builder()
                .id("log-1")
                .eventType(AuditEventType.DOCUMENT_GENERATED)
                .status(AuditLogStatus.SUCCESS)
                .templateCode("contrato")
                .createdAt(Instant.now())
                .build();
        when(mongoTemplate.count(any(Query.class), eq(AuditLogEntity.class))).thenReturn(1L);
        when(mongoTemplate.find(any(Query.class), eq(AuditLogEntity.class))).thenReturn(List.of(existingEntity));

        AuditLogFilter fullFilter = new AuditLogFilter(
                AuditEventType.DOCUMENT_GENERATED,
                AuditLogStatus.SUCCESS,
                "contrato",
                "tpl-1",
                "req-1"
        );
        Page<AuditLogRecord> page = adapter.findAll(fullFilter, PageRequest.of(0, 20));
        assertThat(page.getTotalElements()).isEqualTo(1L);
        assertThat(page.getContent()).hasSize(1);

        // Null filter branch
        adapter.findAll(null, PageRequest.of(0, 10));

        // Delete expired in batch
        Instant cutoff = Instant.now();
        when(repository.findByCreatedAtBefore(eq(cutoff), eq(PageRequest.of(0, 2))))
                .thenReturn(List.of(existingEntity));

        long deleted = adapter.deleteExpiredBefore(cutoff, 2);
        assertThat(deleted).isEqualTo(1L);
        verify(repository).deleteById("log-1");
    }
}
