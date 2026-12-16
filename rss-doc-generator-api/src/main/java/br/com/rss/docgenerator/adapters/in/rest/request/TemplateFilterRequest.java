package br.com.rss.docgenerator.adapters.in.rest.request;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Filtros opcionais para listagem paginada de templates.")
public class TemplateFilterRequest {

    @Schema(description = "Filtra templates pelo tipo (DOCX, ODT, XLSX, ODS, HTML, XML, JSON, CSV ou TXT).",
            example = "DOCX")
    private TemplateType type;

    @Size(max = 100, message = "O parâmetro 'search' deve ter no máximo 100 caracteres.")
    @Schema(description = "Busca textual (case-insensitive) no nome ou código do template.",
            example = "contrato")
    private String search;
}
