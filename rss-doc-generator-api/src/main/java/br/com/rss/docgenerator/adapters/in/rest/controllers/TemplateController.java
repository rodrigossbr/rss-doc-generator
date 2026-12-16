package br.com.rss.docgenerator.adapters.in.rest.controllers;

import br.com.rss.docgenerator.adapters.in.rest.mappers.TemplateRestMapper;
import br.com.rss.docgenerator.adapters.in.rest.request.TemplateExamplePayloadRequest;
import br.com.rss.docgenerator.adapters.in.rest.request.TemplateFilterRequest;
import br.com.rss.docgenerator.adapters.in.rest.request.UpdateTemplateRequest;
import br.com.rss.docgenerator.adapters.in.rest.request.UploadTemplateRequest;
import br.com.rss.docgenerator.adapters.in.rest.response.TemplateExampleGuideResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.TemplateExamplePayloadResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.TemplateResponse;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateExampleFile;
import br.com.rss.docgenerator.core.domain.TemplateFileDownload;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.ports.in.DeleteTemplateInputPort;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplePayloadInputPort;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplesInputPort;
import br.com.rss.docgenerator.core.ports.in.GetTemplateInputPort;
import br.com.rss.docgenerator.core.ports.in.UpdateTemplateInputPort;
import br.com.rss.docgenerator.core.ports.in.UploadTemplateInputPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/templates")
@RequiredArgsConstructor
@Tag(name = "Templates",
        description = "Upload e gerenciamento de templates DOCX, ODT, XLSX, ODS, HTML, XML, JSON, CSV e TXT")
public class TemplateController {

    private final UploadTemplateInputPort uploadTemplateUseCase;
    private final UpdateTemplateInputPort updateTemplateUseCase;
    private final GetTemplateInputPort getTemplateUseCase;
    private final GetTemplateExamplePayloadInputPort getTemplateExamplePayloadUseCase;
    private final GetTemplateExamplesInputPort getTemplateExamplesUseCase;
    private final DeleteTemplateInputPort deleteTemplateUseCase;
    private final TemplateRestMapper mapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Carregar template (.docx, .odt, .xlsx, .ods, .html, .xml, .json, .csv ou .txt)",
            description = "Analisa as variáveis do arquivo e armazena o template no MongoDB (metadados + GridFS).")
    public ResponseEntity<TemplateResponse> upload(@Valid @ModelAttribute UploadTemplateRequest request) {
        DocumentTemplate saved = uploadTemplateUseCase.execute(mapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(saved));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Atualizar metadados e/ou substituir arquivo de um template",
            description = "Atualiza nome, código e descrição. Se um novo arquivo for enviado, valida, re-extrai as "
                    + "variáveis e substitui o binário no GridFS removendo a versão anterior.")
    public ResponseEntity<TemplateResponse> update(
            @PathVariable String id,
            @Valid @ModelAttribute UpdateTemplateRequest request) {
        DocumentTemplate updated = updateTemplateUseCase.execute(mapper.toUpdateCommand(id, request));
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @GetMapping
    @Operation(summary = "Listar templates cadastrados (paginado com filtros)",
            description = "Lista os templates cadastrados com paginação e ordenação Spring Data, aceitando filtros "
                    + "opcionais por 'type' e 'search' (busca em nome ou código).")
    public ResponseEntity<PagedModel<TemplateResponse>> findAll(
            @Valid @ParameterObject TemplateFilterRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        PagedModel<TemplateResponse> response = mapper.toPagedModel(
                getTemplateUseCase.findAll(filter.getType(), filter.getSearch(), pageable));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/examples")
    @Operation(summary = "Listar guias e exemplos de templates para todos os formatos suportados",
            description = "Retorna instruções de sintaxe, conteúdo de exemplo, dados de amostra e link de download "
                    + "de arquivos de modelo para DOCX, ODT, XLSX, ODS, HTML, XML, JSON, CSV e TXT.")
    public ResponseEntity<List<TemplateExampleGuideResponse>> getExamples() {
        List<TemplateExampleGuideResponse> response = getTemplateExamplesUseCase.findAll().stream()
                .map(mapper::toExampleGuideResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/examples/{type}")
    @Operation(summary = "Consultar guia e exemplo de template para um tipo específico")
    public ResponseEntity<TemplateExampleGuideResponse> getExampleByType(@PathVariable TemplateType type) {
        return ResponseEntity.ok(mapper.toExampleGuideResponse(getTemplateExamplesUseCase.findByType(type)));
    }

    @GetMapping("/examples/{type}/download")
    @Operation(summary = "Baixar arquivo de template de exemplo funcional",
            description = "Retorna em streaming binário um arquivo de template pronto (.docx, .odt, .xlsx, .ods, "
                    + ".html, .xml, .json, .csv ou .txt) para referência ou upload direto em POST /api/v1/templates.")
    public ResponseEntity<Resource> downloadExample(@PathVariable TemplateType type) {
        TemplateExampleFile example = getTemplateExamplesUseCase.downloadByType(type);
        return buildDownloadResponse(
                example.fileName(),
                example.mediaType(),
                example.content().length,
                new ByteArrayResource(example.content())
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar metadados e variáveis de um template por ID")
    public ResponseEntity<TemplateResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(mapper.toResponse(getTemplateUseCase.findById(id)));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Baixar arquivo original de um template cadastrado (streaming direto do GridFS)")
    public ResponseEntity<Resource> download(@PathVariable String id) {
        TemplateFileDownload file = getTemplateUseCase.downloadById(id);
        return buildDownloadResponse(
                file.fileName(),
                file.contentType(),
                file.size(),
                new InputStreamResource(file.contentStream())
        );
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Consultar metadados e variáveis de um template pelo código único")
    public ResponseEntity<TemplateResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(mapper.toResponse(getTemplateUseCase.findByCode(code)));
    }

    @GetMapping("/{id}/example-payload")
    @Operation(summary = "Gerar JSON de exemplo para preenchimento de um template por ID",
            description = "Monta um payload pronto para enviar em POST /api/v1/documents/generate com base nas "
                    + "variáveis extraídas do template.")
    public ResponseEntity<TemplateExamplePayloadResponse> getExamplePayloadById(
            @PathVariable String id,
            @Valid @ParameterObject TemplateExamplePayloadRequest request) {
        return ResponseEntity.ok(mapper.toExamplePayloadResponse(
                getTemplateExamplePayloadUseCase.findById(id, request.getOutputFormat())));
    }

    @GetMapping("/code/{code}/example-payload")
    @Operation(summary = "Gerar JSON de exemplo para preenchimento de um template pelo código único",
            description = "Monta um payload pronto para enviar em POST /api/v1/documents/generate com base nas "
                    + "variáveis extraídas do template.")
    public ResponseEntity<TemplateExamplePayloadResponse> getExamplePayloadByCode(
            @PathVariable String code,
            @Valid @ParameterObject TemplateExamplePayloadRequest request) {
        return ResponseEntity.ok(mapper.toExamplePayloadResponse(
                getTemplateExamplePayloadUseCase.findByCode(code, request.getOutputFormat())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover um template por ID")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        deleteTemplateUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<Resource> buildDownloadResponse(
            String fileName,
            String mediaType,
            long contentLength,
            Resource body) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(mediaType));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build());
        if (contentLength >= 0) {
            headers.setContentLength(contentLength);
        }

        return ResponseEntity.ok()
                .headers(headers)
                .body(body);
    }
}
