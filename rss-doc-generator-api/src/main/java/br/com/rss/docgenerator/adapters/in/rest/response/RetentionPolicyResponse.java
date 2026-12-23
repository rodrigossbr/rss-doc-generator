package br.com.rss.docgenerator.adapters.in.rest.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Política ativa de retenção e limpeza automática de cópias geradas e logs de auditoria")
public record RetentionPolicyResponse(
        @Schema(description = "Dias de retenção de cópias salvas no histórico (0 = remoção automática desativada)")
        int generatedDocumentsDays,

        @Schema(description = "Indica se a remoção automática de cópias salvas está habilitada")
        boolean generatedDocumentsAutoCleanupEnabled,

        @Schema(description = "Dias de retenção dos logs de auditoria (0 = remoção automática desativada)")
        int auditLogsDays,

        @Schema(description = "Indica se a remoção automática de logs de auditoria está habilitada")
        boolean auditLogsAutoCleanupEnabled,

        @Schema(description = "Expressão cron da rotina agendada de limpeza")
        String cleanupCron,

        @Schema(description = "Quantidade máxima de registros removidos por lote na rotina agendada")
        int batchSize
) {
}
