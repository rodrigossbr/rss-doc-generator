package br.com.rss.docgenerator.adapters.in.rest.request;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class RequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void shouldValidateUploadTemplateRequest() {
        UploadTemplateRequest invalid = new UploadTemplateRequest();
        invalid.setName("   ");
        invalid.setCode("codigo com espaco!");

        Set<ConstraintViolation<UploadTemplateRequest>> violations = validator.validate(invalid);
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains(
                        "O arquivo do template é obrigatório.",
                        "O campo 'name' é obrigatório.",
                        "O campo 'code' deve conter apenas letras, números, ponto, hífen ou underscore."
                );

        UploadTemplateRequest valid = new UploadTemplateRequest();
        valid.setFile(new MockMultipartFile("file", "contrato.docx", "application/octet-stream", new byte[]{1, 2}));
        valid.setName("Contrato Padrão");
        valid.setCode("contrato-padrao");
        valid.setDescription("Modelo oficial");

        assertThat(validator.validate(valid)).isEmpty();
    }

    @Test
    void shouldValidateGenerateDocumentRequest() {
        GenerateDocumentRequest missingIdentifier = new GenerateDocumentRequest(
                null, " ", OutputFormat.PDF, "doc", false, Map.of());

        assertThat(validator.validate(missingIdentifier))
                .extracting(ConstraintViolation::getMessage)
                .contains("Informe 'templateId' ou 'code' para gerar o documento.");

        GenerateDocumentRequest valid = new GenerateDocumentRequest(
                null, "contrato-padrao", OutputFormat.PDF, "doc", true, Map.of("cliente", "Rodrigo"));

        assertThat(validator.validate(valid)).isEmpty();
    }

    @Test
    void shouldValidateDocumentFilterRequest() {
        DocumentFilterRequest invalid = new DocumentFilterRequest();
        invalid.setCode("a".repeat(81));

        assertThat(validator.validate(invalid))
                .extracting(ConstraintViolation::getMessage)
                .contains("O parâmetro 'code' deve ter no máximo 80 caracteres.");

        DocumentFilterRequest valid = new DocumentFilterRequest();
        valid.setCode("contrato-padrao");
        assertThat(validator.validate(valid)).isEmpty();
    }

    @Test
    void shouldValidateUpdateTemplateRequest() {
        UpdateTemplateRequest validWithoutFile = new UpdateTemplateRequest();
        validWithoutFile.setName("Contrato v2");
        validWithoutFile.setCode("contrato-v2");
        assertThat(validator.validate(validWithoutFile)).isEmpty();

        UpdateTemplateRequest invalid = new UpdateTemplateRequest();
        invalid.setName(" ");
        assertThat(validator.validate(invalid))
                .extracting(ConstraintViolation::getMessage)
                .contains("O campo 'name' é obrigatório.");
    }

    @Test
    void shouldValidateTemplateFilterRequest() {
        TemplateFilterRequest invalid = new TemplateFilterRequest();
        invalid.setSearch("a".repeat(101));

        assertThat(validator.validate(invalid))
                .extracting(ConstraintViolation::getMessage)
                .contains("O parâmetro 'search' deve ter no máximo 100 caracteres.");

        TemplateFilterRequest valid = new TemplateFilterRequest();
        valid.setSearch("contrato");
        assertThat(validator.validate(valid)).isEmpty();
    }
}
