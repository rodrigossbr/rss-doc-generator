package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.GeneratedDocument;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.domain.PdfConversionOptions;
import br.com.rss.docgenerator.core.domain.enums.LineEnding;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TextEncoding;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.in.GenerateDocumentInputPort;
import br.com.rss.docgenerator.core.ports.out.ExcelTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
import br.com.rss.docgenerator.core.ports.out.OpenDocumentTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.PdfConverterOutputPort;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import br.com.rss.docgenerator.core.ports.out.TextTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.ports.out.WordTemplateEngineOutputPort;
import br.com.rss.docgenerator.core.validator.OutputFormatValidator.OutputFormatValidationContext;
import br.com.rss.docgenerator.core.validator.Validator;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GenerateDocumentUseCase implements GenerateDocumentInputPort {

    private final TemplatePersistenceOutputPort templatePersistencePort;
    private final GeneratedDocumentPersistenceOutputPort generatedDocumentPersistencePort;
    private final WordTemplateEngineOutputPort wordEnginePort;
    private final ExcelTemplateEngineOutputPort excelEnginePort;
    private final OpenDocumentTemplateEngineOutputPort openDocumentEnginePort;
    private final TextTemplateEngineOutputPort textEnginePort;
    private final PdfConverterOutputPort pdfConverterPort;
    private final Validator<GenerateDocumentCommand> commandValidator;
    private final Validator<OutputFormatValidationContext> outputFormatValidator;

    @Override
    public GeneratedDocument execute(GenerateDocumentCommand command) {
        commandValidator.validate(command);

        DocumentTemplate template = resolveTemplate(command);
        OutputFormat targetFormat = command.outputFormat() != null
                ? command.outputFormat()
                : template.getType().defaultOutputFormat();

        outputFormatValidator.validate(new OutputFormatValidationContext(template.getType(), targetFormat));

        byte[] templateContent = templatePersistencePort.loadFileContent(template.getStorageFileId());
        Map<String, Object> data = command.data() != null ? command.data() : Collections.emptyMap();

        String baseFileName = resolveBaseFileName(command.outputFileName(), template.getCode());
        TextEncoding encoding = command.charset() != null ? command.charset() : TextEncoding.UTF_8;
        LineEnding lineEnding = command.lineEnding();
        PdfConversionOptions pdfOptions = new PdfConversionOptions(
                targetFormat == OutputFormat.PDFA,
                command.pdfUa());

        byte[] generatedBytes = renderDocument(
                template, targetFormat, templateContent, data, baseFileName, pdfOptions, encoding, lineEnding);

        String finalFileName = baseFileName + "." + targetFormat.getExtension();
        String effectiveMediaType = targetFormat.mediaTypeWithCharset(encoding);
        String storedDocumentId = null;

        if (command.storeCopy()) {
            GeneratedDocumentRecord record = GeneratedDocumentRecord.builder()
                    .templateId(template.getId())
                    .code(template.getCode())
                    .templateName(template.getName())
                    .templateType(template.getType())
                    .outputFormat(targetFormat)
                    .fileName(finalFileName)
                    .contentType(effectiveMediaType)
                    .size(generatedBytes.length)
                    .inputData(data)
                    .build();

            GeneratedDocumentRecord saved = generatedDocumentPersistencePort.save(record, generatedBytes);
            storedDocumentId = saved.getId();
        }

        return GeneratedDocument.fromBytes(
                storedDocumentId,
                finalFileName,
                effectiveMediaType,
                targetFormat,
                generatedBytes);
    }

    private DocumentTemplate resolveTemplate(GenerateDocumentCommand command) {
        if (command.templateId() != null && !command.templateId().isBlank()) {
            return templatePersistencePort.findById(command.templateId().trim())
                    .orElseThrow(() -> new TemplateNotFoundException(
                            "Template não encontrado para o ID: " + command.templateId()));
        }
        String code = command.code().trim().toLowerCase(Locale.ROOT);
        return templatePersistencePort.findByCode(code)
                .orElseThrow(() -> new TemplateNotFoundException(
                        "Template não encontrado para o código: " + command.code()));
    }

    private byte[] renderDocument(
            DocumentTemplate template,
            OutputFormat targetFormat,
            byte[] templateContent,
            Map<String, Object> data,
            String baseFileName,
            PdfConversionOptions pdfOptions,
            TextEncoding encoding,
            LineEnding lineEnding) {

        return switch (template.getType()) {
            case DOCX -> {
                byte[] renderedDocx = wordEnginePort.render(templateContent, data);
                if (targetFormat.isPdf()) {
                    yield pdfConverterPort.convertOfficeToPdf(renderedDocx, baseFileName + ".docx", pdfOptions);
                }
                yield renderedDocx;
            }
            case ODT -> {
                byte[] renderedOdt = openDocumentEnginePort.render(template.getType(), templateContent, data);
                if (targetFormat.isPdf()) {
                    yield pdfConverterPort.convertOfficeToPdf(renderedOdt, baseFileName + ".odt", pdfOptions);
                }
                yield renderedOdt;
            }
            case XLSX -> {
                byte[] renderedXlsx = excelEnginePort.render(templateContent, data);
                if (targetFormat.isPdf()) {
                    yield pdfConverterPort.convertOfficeToPdf(renderedXlsx, baseFileName + ".xlsx", pdfOptions);
                }
                yield renderedXlsx;
            }
            case ODS -> {
                byte[] renderedOds = openDocumentEnginePort.render(template.getType(), templateContent, data);
                if (targetFormat.isPdf()) {
                    yield pdfConverterPort.convertOfficeToPdf(renderedOds, baseFileName + ".ods", pdfOptions);
                }
                yield renderedOds;
            }
            case HTML -> {
                byte[] renderedHtml = textEnginePort.render(template.getType(), templateContent, data);
                if (targetFormat.isPdf()) {
                    yield pdfConverterPort.convertHtmlToPdf(renderedHtml, pdfOptions);
                }
                yield applyTextOptions(renderedHtml, encoding, lineEnding);
            }
            case XML, JSON, CSV, TXT -> {
                byte[] renderedText = textEnginePort.render(template.getType(), templateContent, data);
                yield applyTextOptions(renderedText, encoding, lineEnding);
            }
        };
    }

    private byte[] applyTextOptions(byte[] utf8Bytes, TextEncoding encoding, LineEnding lineEnding) {
        if (encoding == TextEncoding.UTF_8 && lineEnding == null) {
            return utf8Bytes;
        }
        String text = new String(utf8Bytes, StandardCharsets.UTF_8);
        if (lineEnding != null) {
            text = lineEnding.normalize(text);
        }
        return encoding.encode(text);
    }

    private String resolveBaseFileName(String requestedFileName, String fallbackCode) {
        String raw = (requestedFileName != null && !requestedFileName.isBlank())
                ? requestedFileName.trim()
                : fallbackCode;

        String withoutExt = raw.replaceAll("(?i)\\.(docx|odt|xlsx|ods|pdf|html|xml|json|csv|txt)$", "");
        String sanitized = withoutExt.replaceAll("[^a-zA-Z0-9._-]+", "_");
        return sanitized.isBlank() ? "documento" : sanitized;
    }
}
