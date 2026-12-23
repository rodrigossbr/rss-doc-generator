package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.AuditLogFilter;
import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import br.com.rss.docgenerator.core.ports.in.GetAuditLogsInputPort;
import br.com.rss.docgenerator.core.ports.out.AuditLogPersistenceOutputPort;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetAuditLogsUseCase implements GetAuditLogsInputPort {

    private final AuditLogPersistenceOutputPort persistencePort;

    @Override
    public Page<AuditLogRecord> findAll(AuditLogFilter filter, Pageable pageable) {
        AuditLogFilter normalized = normalizeFilter(filter);
        return persistencePort.findAll(normalized, pageable);
    }

    private AuditLogFilter normalizeFilter(AuditLogFilter filter) {
        if (filter == null) {
            return new AuditLogFilter(null, null, null, null, null);
        }
        String normalizedCode = normalizeLower(filter.templateCode());
        String normalizedTemplateId = normalizeTrim(filter.templateId());
        String normalizedRequestId = normalizeTrim(filter.requestId());
        return new AuditLogFilter(
                filter.eventType(),
                filter.status(),
                normalizedCode,
                normalizedTemplateId,
                normalizedRequestId
        );
    }

    private String normalizeLower(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeTrim(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
