package br.com.rss.docgenerator.adapters.in.rest.request;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import java.util.Map;

@Schema(description = "Dados para geração de documento a partir de um template previamente carregado.")
public record GenerateDocumentRequest(

        @Size(max = 64, message = "O campo 'templateId' deve ter no máximo 64 caracteres.")
        @Schema(description = "ID do template no MongoDB (opcional se code for informado).",
                example = "675f1a2b3c4d5e6f7a8b9c0d")
        String templateId,

        @Size(max = 80, message = "O campo 'code' deve ter no máximo 80 caracteres.")
        @Schema(description = "Código único do template (opcional se templateId for informado).",
                example = "contrato-padrao")
        String code,

        @Schema(description = "Formato desejado de saída: DOCX, XLSX, PDF, HTML, XML, CSV ou TXT "
                + "(PDF exige template DOCX). Se omitido, usa o formato nativo do template.",
                example = "PDF")
        OutputFormat outputFormat,

        @Size(max = 120, message = "O campo 'fileName' deve ter no máximo 120 caracteres.")
        @Schema(description = "Nome base desejado para o arquivo gerado (sem extensão obrigatória).",
                example = "contrato-cliente-joao")
        String fileName,

        @Schema(description = "Indica se deve armazenar uma cópia do documento gerado no banco (MongoDB + GridFS). "
                + "Quando true, o ID da cópia é retornado no header 'X-Generated-Document-Id'.",
                example = "true",
                defaultValue = "false")
        Boolean storeCopy,

        @Schema(description = "Mapa de variáveis usadas para preencher os placeholders do template.")
        Map<String, Object> data
) {

    @JsonIgnore
    @AssertTrue(message = "Informe 'templateId' ou 'code' para gerar o documento.")
    public boolean isTemplateIdentifierPresent() {
        boolean hasId = templateId != null && !templateId.isBlank();
        boolean hasCode = code != null && !code.isBlank();
        return hasId || hasCode;
    }
}
