package br.com.rss.docgenerator.config.scheduling;

import br.com.rss.docgenerator.config.properties.RetentionProperties;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Job agendado opcional para limpeza de documentos gerados expirados (metadados + binários GridFS).
 * Permanece desabilitado quando {@code app.retention.generated-documents-days <= 0}.
 */
@Slf4j
@Component
public class GeneratedDocumentRetentionJob {

    private final RetentionProperties properties;
    private final GeneratedDocumentPersistenceOutputPort persistencePort;
    private final Clock clock;

    @Autowired
    public GeneratedDocumentRetentionJob(
            RetentionProperties properties,
            GeneratedDocumentPersistenceOutputPort persistencePort) {
        this(properties, persistencePort, Clock.systemUTC());
    }

    GeneratedDocumentRetentionJob(
            RetentionProperties properties,
            GeneratedDocumentPersistenceOutputPort persistencePort,
            Clock clock) {
        this.properties = properties;
        this.persistencePort = persistencePort;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.retention.cleanup-cron:0 0 3 * * *}")
    public long cleanExpiredDocuments() {
        int retentionDays = properties.generatedDocumentsDays();
        if (retentionDays <= 0) {
            return 0;
        }

        Instant cutoff = Instant.now(clock).minus(Duration.ofDays(retentionDays));
        long removed = persistencePort.deleteExpiredBefore(cutoff, properties.batchSize());
        if (removed > 0) {
            log.info("Limpeza de retenção concluída: {} documento(s) gerado(s) anterior(es) a {} removido(s).",
                    removed, cutoff);
        }
        return removed;
    }
}
