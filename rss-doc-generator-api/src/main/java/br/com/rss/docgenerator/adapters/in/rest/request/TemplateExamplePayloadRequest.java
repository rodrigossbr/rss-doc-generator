package br.com.rss.docgenerator.adapters.in.rest.request;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Opções para geração do payload JSON de exemplo de um template.")
public class TemplateExamplePayloadRequest {

    @Schema(description = "Formato de saída desejado no exemplo (ex.: PDF para templates DOCX). "
            + "Se omitido, usa o formato nativo do template.",
            example = "PDF")
    private OutputFormat outputFormat;
}
