package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.RetentionPolicy;
import br.com.rss.docgenerator.core.ports.in.GetRetentionPolicyInputPort;

public class GetRetentionPolicyUseCase implements GetRetentionPolicyInputPort {

    private final RetentionPolicy policy;

    public GetRetentionPolicyUseCase(
            int generatedDocumentsDays,
            int auditLogsDays,
            String cleanupCron,
            int batchSize) {
        this.policy = new RetentionPolicy(generatedDocumentsDays, auditLogsDays, cleanupCron, batchSize);
    }

    @Override
    public RetentionPolicy execute() {
        return policy;
    }
}
