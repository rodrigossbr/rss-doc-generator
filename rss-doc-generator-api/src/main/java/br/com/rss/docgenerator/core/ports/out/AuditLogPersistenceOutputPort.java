package br.com.rss.docgenerator.core.ports.out;

import br.com.rss.docgenerator.core.domain.AuditLogFilter;
import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditLogPersistenceOutputPort {

    AuditLogRecord save(AuditLogRecord record);

    Page<AuditLogRecord> findAll(AuditLogFilter filter, Pageable pageable);

    long deleteExpiredBefore(Instant cutoff, int batchSize);
}
