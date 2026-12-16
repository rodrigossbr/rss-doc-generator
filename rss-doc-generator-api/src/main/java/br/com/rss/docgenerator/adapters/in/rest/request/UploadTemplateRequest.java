package br.com.rss.docgenerator.adapters.in.rest.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@Schema(description = "Dados do formulário multipart para upload de template.")
public class UploadTemplateRequest {

    @NotNull(message = "O arquivo do template é obrigatório.")
    @Schema(description = "Arquivo de template (.docx, .odt, .xlsx, .ods, .html, .xml, .json, .csv ou .txt).",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private MultipartFile file;

    @NotBlank(message = "O campo 'name' é obrigatório.")
    @Size(max = 120, message = "O campo 'name' deve ter no máximo 120 caracteres.")
    @Schema(description = "Nome amigável do template.",
            example = "Contrato Padrão",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Size(max = 80, message = "O campo 'code' deve ter no máximo 80 caracteres.")
    @Pattern(regexp = "^$|^[a-zA-Z0-9._-]+$",
            message = "O campo 'code' deve conter apenas letras, números, ponto, hífen ou underscore.")
    @Schema(description = "Código único do template (opcional; se omitido, gerado a partir de 'name').",
            example = "contrato-padrao")
    private String code;

    @Size(max = 500, message = "O campo 'description' deve ter no máximo 500 caracteres.")
    @Schema(description = "Descrição opcional do template.",
            example = "Modelo oficial de contrato para clientes PJ.")
    private String description;
}
