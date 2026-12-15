package br.com.rss.docgenerator.adapters.in.rest.response;

import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Variável detectada automaticamente no arquivo de template.")
public record TemplateVariableResponse(
        @Schema(description = "Nome da variável a ser enviada no mapa 'data'.", example = "logo")
        String name,

        @Schema(description = "Tipo da variável: TEXT, IMAGE (Base64), LIST, TABLE ou SECTION.", example = "IMAGE")
        VariableKind kind,

        @Schema(description = "Indica se a variável aceita lista de itens (pode gerar linhas ou novas páginas).",
                example = "false")
        boolean repeatable,

        @Schema(description = "Subcampos disponíveis quando a variável é uma seção/lista repetível.")
        List<TemplateVariableResponse> fields
) {
}
