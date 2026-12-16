package br.com.rss.docgenerator.adapters.in.rest.request;

import br.com.rss.docgenerator.core.domain.enums.LineEnding;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TextEncoding;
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

        @Schema(description = "Formato desejado de saída: DOCX, ODT, XLSX, ODS, PDF, PDFA (PDF/A-2b), "
                + "HTML, XML, JSON, CSV ou TXT. PDF e PDFA são suportados para templates DOCX, ODT, XLSX, "
                + "ODS e HTML. Se omitido, usa o formato nativo.",
                example = "PDFA")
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

        @Schema(description = "Habilita acessibilidade PDF/UA (ISO 14289) quando outputFormat for PDF ou PDFA.",
                example = "false",
                defaultValue = "false")
        Boolean pdfUa,

        @Schema(description = "Codificação de saída para formatos textuais (CSV, TXT, HTML, XML, JSON): "
                + "UTF_8, UTF_8_BOM (ideal para Excel abrir CSV com acentos), ISO_8859_1 ou WINDOWS_1252.",
                example = "UTF_8_BOM")
        TextEncoding charset,

        @Schema(description = "Quebra de linha para formatos textuais (CSV, TXT, XML, JSON, HTML): LF ou CRLF "
                + "(recomendado para arquivos posicionais CNAB/SPED e sistemas legados Windows).",
                example = "CRLF")
        LineEnding lineEnding,

        @Schema(description = "Mapa de variáveis usadas para preencher os placeholders do template.")
        Map<String, Object> data
) {

    public GenerateDocumentRequest(
            String templateId,
            String code,
            OutputFormat outputFormat,
            String fileName,
            Boolean storeCopy,
            Map<String, Object> data) {
        this(templateId, code, outputFormat, fileName, storeCopy, null, null, null, data);
    }

    @JsonIgnore
    @AssertTrue(message = "Informe 'templateId' ou 'code' para gerar o documento.")
    public boolean isTemplateIdentifierPresent() {
        boolean hasId = templateId != null && !templateId.isBlank();
        boolean hasCode = code != null && !code.isBlank();
        return hasId || hasCode;
    }
}
