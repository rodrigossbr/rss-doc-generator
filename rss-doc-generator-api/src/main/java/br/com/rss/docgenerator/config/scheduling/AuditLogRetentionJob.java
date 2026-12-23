package br.com.rss.docgenerator.config.scheduling;

import br.com.rss.docgenerator.config.properties.RetentionProperties;
import br.com.rss.docgenerator.core.ports.out.AuditLogPersistenceOutputPort;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Job agendado para limpeza de logs de auditoria expirados.
 * Permanece desabilitado quando {@code app.retention.audit-logs-days <= 0}.
 */
@Slf4j
@Component
public class AuditLogRetentionJob {

    private final RetentionProperties properties;
    private final AuditLogPersistenceOutputPort persistencePort;
    private final Clock clock;

    @Autowired
    public AuditLogRetentionJob(
            RetentionProperties properties,
            AuditLogPersistenceOutputPort persistencePort) {
        this(properties, persistencePort, Clock.systemUTC());
    }

    AuditLogRetentionJob(
            RetentionProperties properties,
            AuditLogPersistenceOutputPort persistencePort,
            Clock clock) {
        this.properties = properties;
        this.persistencePort = persistencePort;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.retention.cleanup-cron:0 0 3 * * *}")
    public long cleanExpiredAuditLogs() {
        int retentionDays = properties.auditLogsDays();
        if (retentionDays <= 0) {
            return 0;
        }

        Instant cutoff = Instant.now(clock).minus(Duration.ofDays(retentionDays));
        long removed = persistencePort.deleteExpiredBefore(cutoff, properties.batchSize());
        if (removed > 0) {
            log.info("Limpeza de retenção concluída: {} log(s) de auditoria anterior(es) a {} removido(s).",
                    removed, cutoff);
        }
        return removed;
    }
}
