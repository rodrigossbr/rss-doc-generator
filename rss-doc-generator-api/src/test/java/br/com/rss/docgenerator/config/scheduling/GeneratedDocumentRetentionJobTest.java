package br.com.rss.docgenerator.config.scheduling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.config.properties.RetentionProperties;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GeneratedDocumentRetentionJobTest {

    @Mock
    private GeneratedDocumentPersistenceOutputPort persistencePort;

    @Test
    void shouldSkipCleanupWhenRetentionDaysIsZero() {
        RetentionProperties props = new RetentionProperties(0, 90, "0 0 3 * * *", 500);
        GeneratedDocumentRetentionJob job = new GeneratedDocumentRetentionJob(props, persistencePort);

        assertThat(job.cleanExpiredDocuments()).isZero();
        verifyNoInteractions(persistencePort);
    }

    @Test
    void shouldDeleteDocumentsOlderThanConfiguredRetentionDays() {
        Instant now = Instant.parse("2026-12-16T03:00:00Z");
        Instant expectedCutoff = Instant.parse("2026-11-16T03:00:00Z");
        Clock fixedClock = Clock.fixed(now, ZoneOffset.UTC);

        RetentionProperties props = new RetentionProperties(30, 90, "0 0 3 * * *", 250);
        GeneratedDocumentRetentionJob job = new GeneratedDocumentRetentionJob(props, persistencePort, fixedClock);
        when(persistencePort.deleteExpiredBefore(expectedCutoff, 250)).thenReturn(14L);

        long removed = job.cleanExpiredDocuments();

        assertThat(removed).isEqualTo(14L);
        verify(persistencePort).deleteExpiredBefore(expectedCutoff, 250);

        when(persistencePort.deleteExpiredBefore(expectedCutoff, 250)).thenReturn(0L);
        assertThat(job.cleanExpiredDocuments()).isZero();
    }
}
