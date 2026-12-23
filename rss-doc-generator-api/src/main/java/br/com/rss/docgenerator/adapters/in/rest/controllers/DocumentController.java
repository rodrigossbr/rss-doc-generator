package br.com.rss.docgenerator.adapters.in.rest.controllers;

import br.com.rss.docgenerator.adapters.in.rest.mappers.GeneratedDocumentRestMapper;
import br.com.rss.docgenerator.adapters.in.rest.request.DocumentFilterRequest;
import br.com.rss.docgenerator.adapters.in.rest.request.GenerateDocumentRequest;
import br.com.rss.docgenerator.adapters.in.rest.response.GeneratedDocumentResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.RetentionPolicyResponse;
import br.com.rss.docgenerator.adapters.in.rest.response.SupportedDocumentTypeResponse;
import br.com.rss.docgenerator.core.domain.GeneratedDocument;
import br.com.rss.docgenerator.core.ports.in.DeleteGeneratedDocumentInputPort;
import br.com.rss.docgenerator.core.ports.in.GenerateDocumentInputPort;
import br.com.rss.docgenerator.core.ports.in.GetGeneratedDocumentInputPort;
import br.com.rss.docgenerator.core.ports.in.GetRetentionPolicyInputPort;
import br.com.rss.docgenerator.core.ports.in.GetSupportedDocumentTypesInputPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Tag(name = "Documents",
        description = "Geração síncrona (streaming) e histórico de documentos "
                + "DOCX, ODT, XLSX, ODS, PDF, PDF/A, HTML, XML, CSV e TXT")
public class DocumentController {

    public static final String GENERATED_DOCUMENT_ID_HEADER = "X-Generated-Document-Id";

    private final GenerateDocumentInputPort generateDocumentUseCase;
    private final GetGeneratedDocumentInputPort getGeneratedDocumentUseCase;
    private final DeleteGeneratedDocumentInputPort deleteGeneratedDocumentUseCase;
    private final GetSupportedDocumentTypesInputPort getSupportedDocumentTypesUseCase;
    private final GetRetentionPolicyInputPort getRetentionPolicyUseCase;
    private final GeneratedDocumentRestMapper mapper;

    @GetMapping("/retention-policy")
    @Operation(summary = "Consultar política ativa de retenção e limpeza automática",
            description = "Retorna os prazos configurados para remoção automática de cópias salvas no histórico "
                    + "(GridFS) e de logs de auditoria, além da expressão cron e do tamanho de lote da rotina.")
    public ResponseEntity<RetentionPolicyResponse> getRetentionPolicy() {
        return ResponseEntity.ok(mapper.toRetentionPolicyResponse(getRetentionPolicyUseCase.execute()));
    }

    @GetMapping("/supported-types")
    @Operation(summary = "Listar tipos de documentos compatíveis",
            description = "Retorna os tipos de templates aceitos no upload (extensão e MIME type) e os respectivos "
                    + "formatos de saída suportados na geração.")
    public ResponseEntity<List<SupportedDocumentTypeResponse>> getSupportedTypes() {
        List<SupportedDocumentTypeResponse> response = getSupportedDocumentTypesUseCase.execute().stream()
                .map(mapper::toSupportedTypeResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/generate")
    @Operation(summary = "Gerar documento a partir de um template",
            description = "Preenche um template (.docx, .odt, .xlsx, .ods, .html, .xml, .csv ou .txt) "
                    + "já cadastrado e retorna o arquivo em streaming binário. Saída PDF e PDF/A-2b (PDFA) "
                    + "com acessibilidade opcional (pdfUa=true) são suportadas para DOCX, ODT, XLSX, ODS e HTML. "
                    + "Formatos textuais aceitam charset (UTF_8, UTF_8_BOM, ISO_8859_1, WINDOWS_1252) e "
                    + "lineEnding (LF, CRLF). Se 'storeCopy' for true, armazena cópia no MongoDB/GridFS e "
                    + "retorna o ID no header 'X-Generated-Document-Id'.")
    public ResponseEntity<Resource> generate(@Valid @RequestBody GenerateDocumentRequest request) {
        GeneratedDocument document = generateDocumentUseCase.execute(mapper.toCommand(request));
        return buildStreamResponse(document);
    }

    @GetMapping
    @Operation(summary = "Listar cópias de documentos gerados e armazenados (paginado)",
            description = "Lista o histórico paginado de documentos gerados com storeCopy=true, com filtro opcional "
                    + "por templateId ou code e suporte a page, size e sort do Spring Data.")
    public ResponseEntity<PagedModel<GeneratedDocumentResponse>> findAll(
            @Valid @ParameterObject DocumentFilterRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        PagedModel<GeneratedDocumentResponse> response = mapper.toPagedModel(
                getGeneratedDocumentUseCase.findAll(filter.getTemplateId(), filter.getCode(), pageable));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar metadados de um documento gerado armazenado")
    public ResponseEntity<GeneratedDocumentResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(mapper.toResponse(getGeneratedDocumentUseCase.findById(id)));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Baixar cópia armazenada de um documento gerado (streaming direto do GridFS)")
    public ResponseEntity<Resource> download(@PathVariable String id) {
        GeneratedDocument document = getGeneratedDocumentUseCase.downloadById(id);
        return buildStreamResponse(document);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover cópia armazenada de um documento gerado")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        deleteGeneratedDocumentUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<Resource> buildStreamResponse(GeneratedDocument document) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(DownloadMediaTypeResolver.resolveForAttachment(document.contentType()));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(document.fileName(), StandardCharsets.UTF_8)
                .build());
        if (document.size() >= 0) {
            headers.setContentLength(document.size());
        }
        if (document.storedDocumentId() != null) {
            headers.set(GENERATED_DOCUMENT_ID_HEADER, document.storedDocumentId());
        }

        return ResponseEntity.ok()
                .headers(headers)
                .body(new InputStreamResource(document.contentStream()));
    }
}
