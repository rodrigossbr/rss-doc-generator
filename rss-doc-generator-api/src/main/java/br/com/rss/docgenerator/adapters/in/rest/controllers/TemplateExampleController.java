package br.com.rss.docgenerator.adapters.in.rest.controllers;

import br.com.rss.docgenerator.adapters.in.rest.mappers.TemplateRestMapper;
import br.com.rss.docgenerator.adapters.in.rest.response.TemplateExampleGuideResponse;
import br.com.rss.docgenerator.core.domain.TemplateExampleFile;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplesInputPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/template-examples")
@RequiredArgsConstructor
@Tag(name = "Template Examples",
        description = "Guias de sintaxe e arquivos de exemplo prontos para referência e upload de templates")
public class TemplateExampleController {

    private final GetTemplateExamplesInputPort getTemplateExamplesUseCase;
    private final TemplateRestMapper mapper;

    @GetMapping
    @Operation(summary = "Listar guias e exemplos de templates para todos os formatos suportados",
            description = "Retorna instruções de sintaxe, conteúdo de exemplo, dados de amostra e link de download "
                    + "de arquivos de modelo para DOCX, ODT, XLSX, ODS, HTML, XML, JSON, CSV e TXT.")
    public ResponseEntity<List<TemplateExampleGuideResponse>> findAll() {
        List<TemplateExampleGuideResponse> response = getTemplateExamplesUseCase.findAll().stream()
                .map(mapper::toExampleGuideResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{type}")
    @Operation(summary = "Consultar guia e exemplo de template para um tipo específico")
    public ResponseEntity<TemplateExampleGuideResponse> findByType(@PathVariable TemplateType type) {
        return ResponseEntity.ok(mapper.toExampleGuideResponse(getTemplateExamplesUseCase.findByType(type)));
    }

    @GetMapping("/{type}/download")
    @Operation(summary = "Baixar arquivo de template de exemplo funcional",
            description = "Retorna em streaming binário um arquivo de template pronto (.docx, .odt, .xlsx, .ods, "
                    + ".html, .xml, .json, .csv ou .txt) para referência ou upload direto em POST /api/v1/templates.")
    public ResponseEntity<Resource> download(@PathVariable TemplateType type) {
        TemplateExampleFile example = getTemplateExamplesUseCase.downloadByType(type);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(DownloadMediaTypeResolver.resolveForAttachment(example.mediaType()));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(example.fileName(), StandardCharsets.UTF_8)
                .build());
        headers.setContentLength(example.content().length);

        return ResponseEntity.ok()
                .headers(headers)
                .body(new ByteArrayResource(example.content()));
    }
}
