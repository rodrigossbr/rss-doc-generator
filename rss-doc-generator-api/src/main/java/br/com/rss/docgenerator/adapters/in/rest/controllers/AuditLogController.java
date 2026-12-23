package br.com.rss.docgenerator.adapters.in.rest.controllers;

import br.com.rss.docgenerator.adapters.in.rest.mappers.AuditLogRestMapper;
import br.com.rss.docgenerator.adapters.in.rest.request.AuditLogFilterRequest;
import br.com.rss.docgenerator.adapters.in.rest.response.AuditLogResponse;
import br.com.rss.docgenerator.core.ports.in.GetAuditLogsInputPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
@Tag(name = "Audit Logs",
        description = "Consulta paginada dos logs de auditoria de templates e geração de documentos")
public class AuditLogController {

    private final GetAuditLogsInputPort getAuditLogsUseCase;
    private final AuditLogRestMapper mapper;

    @GetMapping
    @Operation(summary = "Listar logs de auditoria (paginado)",
            description = "Retorna o registro de eventos de inclusão, atualização e exclusão de templates, "
                    + "bem como gerações de documentos (com ou sem storeCopy) e falhas de geração.")
    public ResponseEntity<PagedModel<AuditLogResponse>> findAll(
            @Valid @ParameterObject AuditLogFilterRequest filter,
            @ParameterObject
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        PagedModel<AuditLogResponse> response = mapper.toPagedModel(
                getAuditLogsUseCase.findAll(mapper.toFilter(filter), pageable));
        return ResponseEntity.ok(response);
    }
}
