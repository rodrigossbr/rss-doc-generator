package br.com.rss.docgenerator.adapters.in.rest.response;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

@Schema(description = "Guia e exemplo de como construir um template válido para upload.")
public record TemplateExampleGuideResponse(
        @Schema(description = "Tipo do template.", example = "DOCX")
        TemplateType type,

        @Schema(description = "Motor de template utilizado.", example = "POI-TL")
        String engine,

        @Schema(description = "Nome sugerido do arquivo de exemplo.", example = "exemplo-template.docx")
        String fileName,

        @Schema(description = "MIME type do arquivo de template.")
        String mediaType,

        @Schema(description = "Endpoint para download direto de um arquivo de template de exemplo funcional.",
                example = "/api/v1/template-examples/DOCX/download")
        String downloadUrl,

        @Schema(description = "Resumo de uso e capacidades do formato.")
        String summary,

        @Schema(description = "Lista de marcações/sintaxes aceitas neste formato.")
        List<SyntaxRuleResponse> syntaxRules,

        @Schema(description = "Conteúdo textual de exemplo (preenchido para HTML, XML, CSV e TXT; "
                + "nulo para DOCX, ODT, XLSX e ODS).")
        String sampleContent,

        @Schema(description = "Objeto 'data' de exemplo compatível com este template de amostra.")
        Map<String, Object> sampleData
) {

    public record SyntaxRuleResponse(
            String syntax,
            String description
    ) {
    }
}
