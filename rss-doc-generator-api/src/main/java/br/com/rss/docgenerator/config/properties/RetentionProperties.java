package br.com.rss.docgenerator.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.retention")
public record RetentionProperties(
        @DefaultValue("0")
        @Min(value = 0, message = "A propriedade 'app.retention.generated-documents-days' não pode ser negativa.")
        int generatedDocumentsDays,

        @DefaultValue("90")
        @Min(value = 0, message = "A propriedade 'app.retention.audit-logs-days' não pode ser negativa.")
        int auditLogsDays,

        @DefaultValue("0 0 3 * * *")
        @NotBlank(message = "A propriedade 'app.retention.cleanup-cron' é obrigatória.")
        String cleanupCron,

        @DefaultValue("500")
        @Min(value = 1, message = "A propriedade 'app.retention.batch-size' deve ser maior que zero.")
        int batchSize
) {
}
