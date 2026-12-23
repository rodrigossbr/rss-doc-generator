package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.rss.docgenerator.core.domain.RetentionPolicy;
import org.junit.jupiter.api.Test;

class GetRetentionPolicyUseCaseTest {

    @Test
    void shouldReturnConfiguredRetentionPolicyWithCleanupFlags() {
        GetRetentionPolicyUseCase disabledCopies = new GetRetentionPolicyUseCase(0, 90, "0 0 3 * * *", 500);
        RetentionPolicy policy = disabledCopies.execute();

        assertThat(policy.generatedDocumentsDays()).isZero();
        assertThat(policy.isGeneratedDocumentsAutoCleanupEnabled()).isFalse();
        assertThat(policy.auditLogsDays()).isEqualTo(90);
        assertThat(policy.isAuditLogsAutoCleanupEnabled()).isTrue();
        assertThat(policy.cleanupCron()).isEqualTo("0 0 3 * * *");
        assertThat(policy.batchSize()).isEqualTo(500);

        GetRetentionPolicyUseCase enabledCopiesDisabledLogs =
                new GetRetentionPolicyUseCase(30, 0, "0 30 2 * * *", 250);
        RetentionPolicy custom = enabledCopiesDisabledLogs.execute();

        assertThat(custom.generatedDocumentsDays()).isEqualTo(30);
        assertThat(custom.isGeneratedDocumentsAutoCleanupEnabled()).isTrue();
        assertThat(custom.auditLogsDays()).isZero();
        assertThat(custom.isAuditLogsAutoCleanupEnabled()).isFalse();
    }
}
