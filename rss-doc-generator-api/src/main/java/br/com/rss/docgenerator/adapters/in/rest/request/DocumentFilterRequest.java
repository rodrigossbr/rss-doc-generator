package br.com.rss.docgenerator.adapters.in.rest.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Filtros opcionais para consulta do histórico de documentos gerados.")
public class DocumentFilterRequest {

    @Size(max = 64, message = "O parâmetro 'templateId' deve ter no máximo 64 caracteres.")
    @Schema(description = "Filtra documentos gerados pelo ID do template.",
            example = "675f1a2b3c4d5e6f7a8b9c0d")
    private String templateId;

    @Size(max = 80, message = "O parâmetro 'code' deve ter no máximo 80 caracteres.")
    @Schema(description = "Filtra documentos gerados pelo código único do template.",
            example = "contrato-padrao")
    private String code;
}
