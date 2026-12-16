package br.com.rss.docgenerator.adapters.in.rest.mappers;

import br.com.rss.docgenerator.adapters.in.rest.request.UpdateTemplateRequest;
import br.com.rss.docgenerator.adapters.in.rest.request.UploadTemplateRequest;
import br.com.rss.docgenerator.adapters.in.rest.response.TemplateExampleGuideResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.TemplateExampleGuideResponse.SyntaxRuleResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.TemplateExamplePayloadResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.TemplateResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.TemplateVariableResponse;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateExampleGuide;
import br.com.rss.docgenerator.core.domain.TemplateExamplePayload;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.ports.in.UpdateTemplateInputPort.UpdateTemplateCommand;
import br.com.rss.docgenerator.core.ports.in.UploadTemplateInputPort.UploadTemplateCommand;
import java.io.IOException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class TemplateRestMapper {

    public UploadTemplateCommand toCommand(UploadTemplateRequest request) {
        byte[] content = readBytes(request.getFile());
        return new UploadTemplateCommand(
                request.getCode(),
                request.getName(),
                request.getDescription(),
                request.getFile().getOriginalFilename(),
                request.getFile().getContentType(),
                content
        );
    }

    public UpdateTemplateCommand toUpdateCommand(String id, UpdateTemplateRequest request) {
        MultipartFile file = request.getFile();
        if (file != null && file.isEmpty()) {
            throw new InvalidTemplateFileException("O arquivo do template enviado não pode estar vazio.");
        }
        byte[] content = file != null ? readBytes(file) : null;
        String originalFileName = file != null ? file.getOriginalFilename() : null;

        return new UpdateTemplateCommand(
                id,
                request.getCode(),
                request.getName(),
                request.getDescription(),
                originalFileName,
                content
        );
    }

    public TemplateResponse toResponse(DocumentTemplate domain) {
        return new TemplateResponse(
                domain.getId(),
                domain.getCode(),
                domain.getName(),
                domain.getDescription(),
                domain.getType(),
                domain.getOriginalFileName(),
                domain.getContentType(),
                domain.getSize(),
                toVariableResponses(domain.getVariables()),
                domain.getCreatedAt(),
                domain.getUpdatedAt()
        );
    }

    public PagedModel<TemplateResponse> toPagedModel(Page<DocumentTemplate> page) {
        return new PagedModel<>(page.map(this::toResponse));
    }

    public TemplateExamplePayloadResponse toExamplePayloadResponse(TemplateExamplePayload domain) {
        return new TemplateExamplePayloadResponse(
                domain.templateId(),
                domain.code(),
                domain.outputFormat(),
                domain.fileName(),
                domain.storeCopy(),
                domain.data()
        );
    }

    public TemplateExampleGuideResponse toExampleGuideResponse(TemplateExampleGuide domain) {
        List<SyntaxRuleResponse> rules = domain.syntaxRules().stream()
                .map(rule -> new SyntaxRuleResponse(rule.syntax(), rule.description()))
                .toList();

        return new TemplateExampleGuideResponse(
                domain.type(),
                domain.engine(),
                domain.fileName(),
                domain.mediaType(),
                "/api/v1/templates/examples/" + domain.type().name() + "/download",
                domain.summary(),
                rules,
                domain.sampleContent(),
                domain.sampleData()
        );
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new InvalidTemplateFileException("Não foi possível ler o arquivo enviado.");
        }
    }

    private List<TemplateVariableResponse> toVariableResponses(List<TemplateVariable> variables) {
        if (variables == null || variables.isEmpty()) {
            return List.of();
        }
        return variables.stream()
                .map(var -> new TemplateVariableResponse(
                        var.name(),
                        var.kind(),
                        var.repeatable(),
                        toVariableResponses(var.fields())))
                .toList();
    }
}
