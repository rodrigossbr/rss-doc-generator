package br.com.rss.docgenerator.adapters.in.rest.response;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Tipo de documento suportado para upload de template e seus formatos de saída compatíveis.")
public record SupportedDocumentTypeResponse(
        @Schema(description = "Tipo do template.", example = "DOCX")
        TemplateType type,

        @Schema(description = "Extensão de arquivo aceita no upload (sem ponto).", example = "docx")
        String extension,

        @Schema(description = "MIME type do arquivo de template.",
                example = "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
        String mediaType,

        @Schema(description = "Formato de saída padrão quando outputFormat é omitido.", example = "DOCX")
        OutputFormat defaultOutputFormat,

        @Schema(description = "Lista de formatos de saída compatíveis com este tipo de template.",
                example = "[\"DOCX\", \"PDF\"]")
        List<OutputFormat> supportedOutputFormats
) {
}
