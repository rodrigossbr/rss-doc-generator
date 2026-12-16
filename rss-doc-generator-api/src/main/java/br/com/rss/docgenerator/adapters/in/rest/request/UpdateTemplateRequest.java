package br.com.rss.docgenerator.adapters.in.rest.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@Schema(description = "Dados do formulário multipart para atualização de metadados "
        + "e/ou substituição do arquivo do template.")
public class UpdateTemplateRequest {

    @Schema(description = "Novo arquivo de template (opcional; se enviado, substitui o arquivo atual "
            + "e re-extrai as variáveis).")
    private MultipartFile file;

    @NotBlank(message = "O campo 'name' é obrigatório.")
    @Size(max = 120, message = "O campo 'name' deve ter no máximo 120 caracteres.")
    @Schema(description = "Nome amigável do template.",
            example = "Contrato Padrão v2",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Size(max = 80, message = "O campo 'code' deve ter no máximo 80 caracteres.")
    @Pattern(regexp = "^$|^[a-zA-Z0-9._-]+$",
            message = "O campo 'code' deve conter apenas letras, números, ponto, hífen ou underscore.")
    @Schema(description = "Código único do template (opcional; se omitido, mantém o código atual).",
            example = "contrato-padrao")
    private String code;

    @Size(max = 500, message = "O campo 'description' deve ter no máximo 500 caracteres.")
    @Schema(description = "Descrição opcional do template.")
    private String description;
}
