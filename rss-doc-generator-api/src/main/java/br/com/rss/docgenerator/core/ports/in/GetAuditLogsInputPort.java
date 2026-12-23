package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.AuditLogFilter;
import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GetAuditLogsInputPort {

    Page<AuditLogRecord> findAll(AuditLogFilter filter, Pageable pageable);
}
