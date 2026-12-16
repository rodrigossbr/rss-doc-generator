package br.com.rss.docgenerator.core.validator;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.validator.TemplateFileValidator.TemplateFileValidationContext;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class TemplateFileValidator implements Validator<TemplateFileValidationContext> {

    private static final String SUPPORTED_EXTENSIONS = Arrays.stream(TemplateType.values())
            .map(type -> "." + type.getExtension())
            .collect(Collectors.joining(", "));

    @Override
    public void validate(TemplateFileValidationContext target) {
        if (target.content() == null || target.content().length == 0) {
            throw new InvalidTemplateFileException("O arquivo do template não pode estar vazio.");
        }

        TemplateType type = resolveAndValidateExtension(target.originalFileName());

        if (type.isZipArchive()) {
            validateZipArchive(target.content(), type);
        } else {
            validateTextContent(target.content(), type);
        }
    }

    private TemplateType resolveAndValidateExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            throw new InvalidTemplateFileException(
                    "Nome de arquivo inválido. Extensões suportadas: " + SUPPORTED_EXTENSIONS + ".");
        }
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        return TemplateType.fromExtension(ext)
                .orElseThrow(() -> new InvalidTemplateFileException(
                        "Formato não suportado (." + ext
                                + "). Extensões suportadas: " + SUPPORTED_EXTENSIONS + "."));
    }

    private void validateZipArchive(byte[] content, TemplateType type) {
        boolean isZipArchive = content.length >= 4
                && content[0] == 0x50
                && content[1] == 0x4B
                && content[2] == 0x03
                && content[3] == 0x04;
        if (!isZipArchive) {
            throw new InvalidTemplateFileException(
                    "O arquivo enviado não é um documento " + type.name() + " (." + type.getExtension() + ") válido.");
        }
    }

    private void validateTextContent(byte[] content, TemplateType type) {
        for (byte b : content) {
            if (b == 0) {
                throw new InvalidTemplateFileException(
                        "O arquivo ." + type.getExtension() + " contém dados binários inválidos.");
            }
        }
        try {
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(content));
        } catch (CharacterCodingException ex) {
            throw new InvalidTemplateFileException(
                    "O arquivo ." + type.getExtension() + " deve estar codificado em UTF-8 válido.");
        }
    }

    public record TemplateFileValidationContext(
            String originalFileName,
            byte[] content
    ) {
    }
}
