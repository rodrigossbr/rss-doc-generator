package br.com.rss.docgenerator.config.scheduling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.config.properties.RetentionProperties;
import br.com.rss.docgenerator.core.ports.out.AuditLogPersistenceOutputPort;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuditLogRetentionJobTest {

    @Mock
    private AuditLogPersistenceOutputPort persistencePort;

    @Test
    void shouldSkipCleanupWhenAuditLogsDaysIsZero() {
        RetentionProperties props = new RetentionProperties(0, 0, "0 0 3 * * *", 500);
        AuditLogRetentionJob job = new AuditLogRetentionJob(props, persistencePort);

        assertThat(job.cleanExpiredAuditLogs()).isZero();
        verifyNoInteractions(persistencePort);
    }

    @Test
    void shouldDeleteAuditLogsOlderThanConfiguredDays() {
        Instant now = Instant.parse("2026-12-22T03:00:00Z");
        Instant expectedCutoff = Instant.parse("2026-09-23T03:00:00Z");
        Clock fixedClock = Clock.fixed(now, ZoneOffset.UTC);

        RetentionProperties props = new RetentionProperties(0, 90, "0 0 3 * * *", 250);
        AuditLogRetentionJob job = new AuditLogRetentionJob(props, persistencePort, fixedClock);
        when(persistencePort.deleteExpiredBefore(expectedCutoff, 250)).thenReturn(7L);

        assertThat(job.cleanExpiredAuditLogs()).isEqualTo(7L);
        verify(persistencePort).deleteExpiredBefore(expectedCutoff, 250);

        when(persistencePort.deleteExpiredBefore(expectedCutoff, 250)).thenReturn(0L);
        assertThat(job.cleanExpiredAuditLogs()).isZero();
    }
}
