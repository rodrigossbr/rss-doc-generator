package br.com.rss.docgenerator.adapters.in.rest.request;

import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Filtros opcionais para consulta paginada dos logs de auditoria.")
public class AuditLogFilterRequest {

    @Schema(description = "Filtra por tipo de evento de auditoria.", example = "DOCUMENT_GENERATED")
    private AuditEventType eventType;

    @Schema(description = "Filtra por status da operação.", example = "SUCCESS")
    private AuditLogStatus status;

    @Size(max = 80, message = "O parâmetro 'templateCode' deve ter no máximo 80 caracteres.")
    @Schema(description = "Filtra por código do template (busca parcial case-insensitive).",
            example = "contrato-padrao")
    private String templateCode;

    @Size(max = 64, message = "O parâmetro 'templateId' deve ter no máximo 64 caracteres.")
    @Schema(description = "Filtra pelo ID do template.", example = "675f1a2b3c4d5e6f7a8b9c0d")
    private String templateId;

    @Size(max = 64, message = "O parâmetro 'requestId' deve ter no máximo 64 caracteres.")
    @Schema(description = "Filtra pelo identificador de correlação da requisição (X-Request-Id).",
            example = "9c3d2a1b-4e5f-6789-abcd-ef0123456789")
    private String requestId;
}
